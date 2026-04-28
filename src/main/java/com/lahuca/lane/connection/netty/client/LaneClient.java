package com.lahuca.lane.connection.netty.client;

import com.lahuca.lane.ReconnectConnection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.netty.FrameCodec;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.request.RequestPacket;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.Request;
import com.lahuca.lane.connection.request.RequestHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public abstract class LaneClient extends RequestHandler implements ReconnectConnection {
    private final @NotNull EventLoopGroup workerGroup;
    private final @NotNull Bootstrap connectionBootstrap;

    private final @NotNull String clientId;
    private final @NotNull String controllerAddress;
    private final int controllerPort;

    private boolean reconnect = true;
    private Channel channel;
    private PacketListener listener;
    private int failedConnects = 0;

    public LaneClient(@NotNull String clientId, @NotNull String controllerAddress, int controllerPort, boolean useSSL, @Nullable String authSecret) {
        this.clientId = clientId;
        this.controllerAddress = controllerAddress;
        this.controllerPort = controllerPort;

        this.workerGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        this.connectionBootstrap = new Bootstrap()
                .group(workerGroup)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                        ChannelPipeline pipeline = channel.pipeline();

                        // TODO: Add length decoder (anti-fragmentation)
                        pipeline.addLast("timeout", new IdleStateHandler(60, 0, 30, TimeUnit.SECONDS));
                        pipeline.addLast("frame-discard", new FrameDiscarder(clientId));
                        pipeline.addLast("frame-codec", new FrameCodec());
                        pipeline.addLast("handshake", new HandshakeIssuer(LaneClient.this, authSecret));
                        pipeline.addLast("keep-alive", new KeepAliveHandler(clientId));
                        pipeline.addLast("frame-handler", new ClientPacketHandler(LaneClient.this));
                    }
                });
    }

    @NotNull
    public Optional<PacketListener> getListener() {
        return Optional.ofNullable(listener);
    }

    public void setListener(@Nullable PacketListener listener) {
        this.listener = listener;
    }

    @Override
    public void initialise(@NotNull PacketListener listener) throws IOException {
        this.listener = listener;
        connect();
    }

    @Override
    public void close() {
        if (this.channel != null)
            this.channel.close();
        stopTask();
        stopExecutor();
        this.workerGroup.shutdownGracefully();
        onClose(true);
    }

    public void sendPacket(@NotNull Packet packet, @Nullable String destination) {
        if (channel == null || !channel.isActive())
            return;
        if (destination != null && destination.equals(clientId))
            return;
        channel.writeAndFlush(new PacketFrame(packet, clientId, destination));
    }

    @Override
    public <D, T extends Payload.Response<D>> Request<D, T> sendRequestPacket(Payload.@NotNull Request<T> request, @Nullable String destination) {
        return sendRequest(request(), request, destination);
    }

    @Override
    public <D, T extends Payload.Response<D>> Request<D, T> sendRequestPacket(Payload.@NotNull Request<T> request, @Nullable String destination, int timeoutSeconds) {
        return sendRequest(request(timeoutSeconds), request, destination);
    }

    @Override
    public boolean retrieveResponse(long requestId, Payload.@NotNull Response<?> response) {
        return response(requestId, response);
    }

    public boolean isConnected() {
        return channel != null && channel.isActive();
    }

    @Override
    public void connect() {
        this.connectionBootstrap.connect(controllerAddress, controllerPort).addListener((ChannelFutureListener) future -> {
            if (future.isSuccess()) {
                this.failedConnects = 0;
                this.channel = future.channel();
            } else {
                if (this.failedConnects >= 3) {
                    disableReconnect();
                    close();
                    return;
                }
                this.failedConnects++;
                workerGroup.schedule(this::connect, 30, TimeUnit.SECONDS);
            }
        });
    }

    @Override
    public void reconnect() {
        onClose(!reconnect);
        if (reconnect)
            workerGroup.schedule(this::connect, 30, TimeUnit.SECONDS);
    }

    @Override
    public void disableReconnect() {
        reconnect = false;
        if (channel != null) stopExecutor();
    }

    private <D, T extends Payload.Response<D>> Request<D, T> sendRequest(@NotNull Request<D, T> request, @NotNull Payload.Request<?> payload, @Nullable String destination) {
        sendPacket(new RequestPacket(request.getRequestId(), payload), destination);
        return request;
    }

    @NotNull
    public String getClientId() {
        return this.clientId;
    }

    public abstract void onClose(boolean finalClose);

}

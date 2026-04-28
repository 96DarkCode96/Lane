package com.lahuca.lane.connection.netty.server;

import com.lahuca.lane.connection.auth.AuthenticationService;
import com.lahuca.lane.connection.Connection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.netty.FrameCodec;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.request.RequestPacket;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.Request;
import com.lahuca.lane.connection.request.RequestHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public class LaneServer extends RequestHandler implements Connection {
    private final @NotNull EventLoopGroup bossGroup;
    private final @NotNull EventLoopGroup workerGroup;
    private final @NotNull Map<String, ServerConnection> clients = new ConcurrentHashMap<>();
    private final @NotNull AuthenticationService authService;
    private final int port;
    private @Nullable Consumer<String> onClientRemove;
    private Channel serverChannel;

    public LaneServer(int port, boolean useSSL, @NotNull AuthenticationService authService) {
        this.port = port;
        this.bossGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        this.workerGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        this.authService = authService;
    }

    @Override
    public void initialise(@NotNull PacketListener listener) throws IOException {
        ServerBootstrap bootstrap = new ServerBootstrap()
                .group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                        ChannelPipeline pipeline = channel.pipeline();
                        ServerConnection handler = new ServerConnection(LaneServer.this, listener) {
                            @Override
                            public void unregisterClient(@NotNull String clientId) {
                                clients.remove(clientId);
                                if (onClientRemove != null)
                                    onClientRemove.accept(clientId);
                            }
                        };
                        // TODO: Add length decoder (anti-fragmentation)
                        pipeline.addLast("timeout", new IdleStateHandler(60, 0, 30, TimeUnit.SECONDS));
                        pipeline.addLast("frame-forward", new FrameForwarder(LaneServer.this));
                        pipeline.addLast("frame-codec", new FrameCodec());
                        pipeline.addLast("handshake", new HandshakeHandler(authService) {
                            @Override
                            public boolean register(@NotNull String clientId) {
                                if (clients.containsKey(clientId))
                                    return false;
                                clients.put(clientId, handler);
                                listener.onConnect();
                                return true;
                            }
                        });
                        pipeline.addLast("keep-alive", new KeepAliveHandler());
                        pipeline.addLast("frame-handler", handler);
                    }

                });
        this.serverChannel = bootstrap.bind(port).syncUninterruptibly().channel();
    }

    @Override
    public void close() {
        if (this.serverChannel != null)
            serverChannel.close();
        stopExecutor();
        clients.clear(); // TODO: Check, if its needed to close manually ?
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }

    public void sendPacket(@NotNull Packet packet, @Nullable String destination) {
        if (destination == null)
            return;
        ServerConnection client = clients.get(destination);
        if (client == null)
            return;
        client.sendPacket(packet);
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
        return serverChannel != null && serverChannel.isActive();
    }

    public boolean sendRawPacket(@NotNull String destination, @NotNull ByteBuf byteBuf) {
        ServerConnection client = clients.get(destination);
        if (client == null)
            return false;
        Channel channel = client.getChannel().orElse(null);
        if (channel == null || !channel.isActive())
            return false;
        channel.writeAndFlush(byteBuf);
        return true;
    }

    private <D, T extends Payload.Response<D>> Request<D, T> sendRequest(@NotNull Request<D, T> request, @NotNull Payload.Request<?> payload, @Nullable String destination) {
        sendPacket(new RequestPacket(request.getRequestId(), payload), destination);
        return request;
    }

    public void setOnClientRemove(@NotNull Consumer<String> onClientRemove) {
        this.onClientRemove = onClientRemove;
    }
}

package com.lahuca.lane.connection.netty.server;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.netty.PacketListener;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.AttributeKey;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public abstract class ServerConnection extends SimpleChannelInboundHandler<PacketFrame> {

    public static final @NotNull AttributeKey<String> CLIENT_ID = AttributeKey.valueOf("CLIENT_ID");

    private final @NotNull LaneServer server;
    private @NotNull PacketListener listener;
    private Channel channel;

    ServerConnection(@NotNull LaneServer server, @NotNull PacketListener listener) {
        this.server = server;
        this.listener = listener;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, PacketFrame msg) throws Exception {
        if (msg.to() != null) throw new IllegalStateException("FrameForwarder failed to forward!");

        msg.packet().handle(listener, msg.from());
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.channel = ctx.channel();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        getClientId().ifPresent(this::unregisterClient);
        this.channel = null;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();// TODO
        ctx.close();
    }

    public void sendPacket(@NotNull Packet packet) {
        getClientId().ifPresent(clientId -> sendFrame(new PacketFrame(packet, null, clientId)));
    }

    public void sendFrame(@NotNull PacketFrame msg) {
        if (this.channel != null && this.channel.isActive())
            this.channel.writeAndFlush(msg);
    }

    @NotNull
    public Optional<Channel> getChannel() {
        return Optional.ofNullable(this.channel);
    }

    @NotNull
    public Optional<String> getClientId() {
        return getChannel().map(c -> c.attr(CLIENT_ID).get());
    }

    public abstract void unregisterClient(@NotNull String clientId);
}

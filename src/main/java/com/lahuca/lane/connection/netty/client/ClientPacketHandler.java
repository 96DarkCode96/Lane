package com.lahuca.lane.connection.netty.client;

import com.lahuca.lane.connection.PacketFrame;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class ClientPacketHandler extends SimpleChannelInboundHandler<PacketFrame> {

    private final @NotNull LaneClient laneClient;

    public ClientPacketHandler(@NotNull LaneClient laneClient) {
        this.laneClient = laneClient;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, PacketFrame msg) throws Exception {
        laneClient.getListener().ifPresent(listener -> msg.packet().handle(listener, msg.from()));
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        laneClient.reconnect();
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}

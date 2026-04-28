package com.lahuca.lane.connection.netty.client;

import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class HandshakeIssuer extends ChannelInboundHandlerAdapter {

    private final @NotNull LaneClient laneClient;

    public HandshakeIssuer(@NotNull LaneClient laneClient) {
        this.laneClient = laneClient;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        ctx.writeAndFlush(new PacketFrame(new ConnectionHandshakePacket(laneClient.getId()), laneClient.getId(), null));
        ctx.pipeline().remove(this);
        super.channelActive(ctx);
        laneClient.getListener().ifPresent(PacketListener::onConnect);
    }
}

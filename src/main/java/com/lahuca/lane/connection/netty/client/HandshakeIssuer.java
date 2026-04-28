package com.lahuca.lane.connection.netty.client;

import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class HandshakeIssuer extends ChannelInboundHandlerAdapter {

    private final @NotNull LaneClient laneClient;
    private final @Nullable String authSecret;

    public HandshakeIssuer(@NotNull LaneClient laneClient, @Nullable String authSecret) {
        this.laneClient = laneClient;
        this.authSecret = (authSecret == null || authSecret.isBlank()) ? null : authSecret;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        ConnectionHandshakePacket handshakePacket = ConnectionHandshakePacket.of(laneClient.getClientId(), authSecret);
        ctx.writeAndFlush(new PacketFrame(handshakePacket, laneClient.getClientId(), null));
        ctx.pipeline().remove(this);
        super.channelActive(ctx);
        laneClient.getListener().ifPresent(PacketListener::onConnect);
    }
}

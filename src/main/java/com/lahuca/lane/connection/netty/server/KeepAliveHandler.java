package com.lahuca.lane.connection.netty.server;

import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.packet.connection.KeepAliveRequestPacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveResponsePacket;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class KeepAliveHandler extends SimpleChannelInboundHandler<PacketFrame> {
    private volatile Integer pendingChallenge = null;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, PacketFrame msg) throws Exception {
        switch (msg.packet()) {
            case KeepAliveRequestPacket(int challenge, long time) ->
                    ctx.writeAndFlush(new PacketFrame(new KeepAliveResponsePacket(challenge), msg.to(), msg.from()));
            case KeepAliveResponsePacket(int challenge, long time) -> {
                if (pendingChallenge != null && pendingChallenge == challenge) {
                    pendingChallenge = null;
                } else {
                    ctx.close(); // Received wrong keep alive challenge
                }
            }
            default -> ctx.fireChannelRead(msg);
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (!(evt instanceof IdleStateEvent event)) {
            super.userEventTriggered(ctx, evt);
            return;
        }
        if (event.state() == IdleState.READER_IDLE) {
            ctx.close(); // Idle without responding to keepalive packets
        } else if (event.state() == IdleState.ALL_IDLE) {
            String to = ctx.channel().attr(ServerConnection.CLIENT_ID).get();
            if (to == null) {
                ctx.close(); // Idle without sending handshake
                return;
            }

            long time = System.currentTimeMillis();
            pendingChallenge = ThreadLocalRandom.current().nextInt();
            ctx.writeAndFlush(new PacketFrame(new KeepAliveRequestPacket(pendingChallenge, time), null, to, time));
        }
    }
}

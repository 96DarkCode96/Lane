package com.lahuca.lane.connection.netty.server;

import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class FrameForwarder extends SimpleChannelInboundHandler<ByteBuf> {

    private final @NotNull LaneServer server;

    public FrameForwarder(@NotNull LaneServer server) {
        super(false);
        this.server = server;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) throws Exception {
        msg.markReaderIndex();
        String to = Codecs.NULL_STRING.decode(msg);
        msg.resetReaderIndex();
        if (to == null) {
            ctx.fireChannelRead(msg);
        } else if (!server.sendRawPacket(to, msg)) {
            msg.release();
        }
    }
}

package com.lahuca.lane.connection.netty.client;

import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class FrameDiscarder extends SimpleChannelInboundHandler<ByteBuf> {

    private final @NotNull String clientId;

    public FrameDiscarder(@NotNull String clientId) {
        super(false);
        this.clientId = clientId;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) throws Exception {
        msg.markReaderIndex();
        String to = Codecs.NULL_STRING.decode(msg);
        msg.resetReaderIndex();
        if (to != null && to.equals(clientId)) {
            ctx.fireChannelRead(msg);
        } else {
            msg.release();
        }
    }
}

package com.lahuca.lane.connection.netty;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageCodec;

import java.util.List;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public class FrameCodec extends ByteToMessageCodec<PacketFrame> {

    @Override
    protected void encode(ChannelHandlerContext ctx, PacketFrame msg, ByteBuf out) throws Exception {
        Codecs.NULL_STRING.encode(out, msg.to());
        Codecs.NULL_STRING.encode(out, msg.from());
        Codecs.LONG.encode(out, msg.sentAt());
        PacketType.getPacketCodec().encode(out, msg.packet());
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String to = Codecs.NULL_STRING.decode(in);
        String from = Codecs.NULL_STRING.decode(in);
        long sentAt = Codecs.LONG.decode(in);
        Packet packet = PacketType.getPacketCodec().decode(in);

        out.add(new PacketFrame(packet, from, to, sentAt));
    }
}

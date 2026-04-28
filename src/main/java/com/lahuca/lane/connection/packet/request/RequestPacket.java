/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 21-3-2024 at 15:58 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.lane.connection.packet.request;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadFlow;
import com.lahuca.lane.connection.request.RequestHelper;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record RequestPacket(long requestId, @NotNull Payload.Request<?> payload) implements Packet {

    public static final @NotNull Codec<ByteBuf, RequestPacket> PACKET_CODEC = new Codec<>() {
        @Override
        public RequestPacket decode(ByteBuf stream) {
            long requestId = Codecs.LONG.decode(stream);
            Payload decode = PayloadFlow.REQUEST.getPayloadCodec().decode(stream);

            return new RequestPacket(requestId, (Payload.Request<?>) decode);
        }

        @Override
        public void encode(ByteBuf stream, RequestPacket value) {
            Codecs.LONG.encode(stream, value.requestId);
            PayloadFlow.REQUEST.getPayloadCodec().encode(stream, value.payload);
        }
    };

    @Override
    public void handle(@NotNull PacketListener listener, @Nullable String from) {
        listener.handleRequest(new RequestHelper(payload, from) {
            @Override
            public void response(Payload.@NotNull Response<?> response) {
                listener.getConnection().sendPacket(new ResponsePacket(requestId, response), from);
            }
        });
    }

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.REQUEST_PACKET;
    }
}

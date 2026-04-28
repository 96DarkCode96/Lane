package com.lahuca.lane.connection.packet.request;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadFlow;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _Neko1
 * @date 19.03.2024
 **/
public record ResponsePacket(long requestId, @NotNull Payload.Response<?> payload) implements Packet {

    public static final @NotNull Codec<ByteBuf, ResponsePacket> PACKET_CODEC = new Codec<>() {
        @Override
        public ResponsePacket decode(ByteBuf stream) {
            long requestId = Codecs.LONG.decode(stream);
            Payload decode = PayloadFlow.RESPONSE.getPayloadCodec().decode(stream);

            return new ResponsePacket(requestId, (Payload.Response<?>) decode);
        }

        @Override
        public void encode(ByteBuf stream, ResponsePacket value) {
            Codecs.LONG.encode(stream, value.requestId);
            PayloadFlow.RESPONSE.getPayloadCodec().encode(stream, value.payload);
        }
    };

    @Override
    public void handle(@NotNull PacketListener listener, @Nullable String from) {
        if (listener.getConnection().retrieveResponse(requestId, payload))
            return;
        // TODO Well, log about packet that is not wanted.
    }

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.RESPONSE_PACKET;
    }
}

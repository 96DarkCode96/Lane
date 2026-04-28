package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.IdPayloadCodec;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public enum PayloadFlow {
    REQUEST, RESPONSE;

    private final @NotNull IdPayloadCodec payloadCodec = new IdPayloadCodec();

    @Contract("_, _ -> new")
    public @NotNull <T extends Payload> PayloadType<T> register(@NotNull Key payloadId, @NotNull Codec<ByteBuf, T> codec) {
        PayloadType<T> type = new PayloadType<>(this, payloadId);
        payloadCodec.addPayload(type, codec);
        return type;
    }

    @NotNull
    public Codec<ByteBuf, Payload> getPayloadCodec() {
        return payloadCodec;
    }

}

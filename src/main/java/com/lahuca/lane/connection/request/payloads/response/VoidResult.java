package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public final class VoidResult implements Payload.Response<Void> {

    public static final @NotNull VoidResult INSTANCE = new VoidResult();
    public static final @NotNull Codec<ByteBuf, VoidResult> CODEC = Codecs.unit(INSTANCE);

    private VoidResult() {
    }

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.VOID;
    }

    @Override
    public Void data() {
        return null;
    }
}
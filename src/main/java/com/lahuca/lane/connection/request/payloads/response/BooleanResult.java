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
public final class BooleanResult implements Payload.Response<Boolean> {

    public static final @NotNull BooleanResult SUCCESS = new BooleanResult(true);
    public static final @NotNull BooleanResult FAILED = new BooleanResult(false);

    public static final @NotNull Codec<ByteBuf, BooleanResult> CODEC = Codecs.BOOL.map(BooleanResult::isSuccess, v -> v == Boolean.TRUE ? SUCCESS : FAILED);

    private final boolean value;

    private BooleanResult(boolean value) {
        this.value = value;
    }

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.BOOLEAN;
    }

    public boolean isSuccess() {
        return value;
    }

    @Override
    public Boolean data() {
        return value;
    }
}
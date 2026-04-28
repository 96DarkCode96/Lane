package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record UUIDResult(@Nullable UUID data) implements Payload.Response<UUID> {

    public static final @NotNull Codec<ByteBuf, UUIDResult> CODEC = Codec.composite(
            Codecs.nullable(Codecs.UUID), UUIDResult::data,
            UUIDResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.UUID;
    }

}
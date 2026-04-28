package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record StringResult(@Nullable String data) implements Payload.Response<String> {

    public static final @NotNull Codec<ByteBuf, StringResult> CODEC = Codec.composite(
            Codecs.NULL_STRING, StringResult::data,
            StringResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.STRING;
    }

}
package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.*;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.StringJoiner;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record Error(@NotNull ResponseError errorType, @Nullable String message) implements Payload.Response<String> {

    public static final @NotNull Codec<ByteBuf, Error> CODEC = Codec.composite(
            Codecs.enumeration(ResponseError.class), Error::errorType,
            Codecs.NULL_STRING, Error::message,
            Error::new
    );

    public Error(@NotNull ResponseError errorType) {
        this(errorType, null);
    }

    public Error(@NotNull String message) {
        this(ResponseError.UNKNOWN, message);
    }

    public Error(@NotNull Throwable throwable) {
        this(ResponseError.EXCEPTION, throwable.getMessage());
    }

    @Override
    public String data() {
        return message == null ? errorType.name() : message;
    }

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.ERROR;
    }

    @Contract("-> new")
    public ResponseErrorException exception() {
        return new ResponseErrorException(this);
    }

    @Override
    public @NonNull String toString() {
        return new StringJoiner(", ", Error.class.getSimpleName() + "[", "]")
                .add("errorType='" + errorType.name() + "'")
                .add("message='" + message + "'")
                .toString();
    }
}
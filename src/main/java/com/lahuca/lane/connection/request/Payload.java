package com.lahuca.lane.connection.request;

import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public sealed interface Payload {
    @NotNull PayloadType<? extends Payload> type();

    non-sealed interface Request<R extends Response<?>> extends Payload {
    }

    non-sealed interface Response<T> extends Payload {
        T data();
    }
}

package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.request.payloads.response.Error;
import org.jetbrains.annotations.Contract;

import java.util.concurrent.CompletableFuture;

/**
 * A record that holds the data for when a response is failed.
 * This is parsed from the throwable.
 *
 */
public enum ResponseError {
    CONTROLLER_DISCONNECTED,
    NO_FREE_SLOTS,
    INVALID_ID,
    INVALID_PLAYER,
    ILLEGAL_STATE,
    ILLEGAL_ARGUMENT,
    INSUFFICIENT_RIGHTS,
    EXCEPTION,
    UNKNOWN;

    @Contract("-> new")
    public ResponseErrorException exception() {
        return new Error(this).exception();
    }

    @Contract("-> new")
    public <T> CompletableFuture<T> failedFuture() {
        return CompletableFuture.failedFuture(exception());
    }
}

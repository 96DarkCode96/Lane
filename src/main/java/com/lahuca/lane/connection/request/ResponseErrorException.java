package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.request.payloads.response.Error;
import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;

public class ResponseErrorException extends RuntimeException {

    private final @NotNull Error responseError;

    public ResponseErrorException(@NotNull Error responseError) {
        super("An error occurred on the other side of the connection: " + responseError.message());
        this.responseError = responseError;
    }

    public ResponseErrorException(@NotNull String message) {
        this(new Error(ResponseError.UNKNOWN, message));
    }

    @NotNull
    public Error getResponseError() {
        return responseError;
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", ResponseErrorException.class.getSimpleName() + "[", "]")
                .add("message='" + getMessage() + "'")
                .add("responseError=" + responseError)
                .toString();
    }
}

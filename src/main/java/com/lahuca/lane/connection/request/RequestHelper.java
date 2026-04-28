package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.request.payloads.response.BooleanResult;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.connection.request.payloads.response.Error;
import com.lahuca.lane.connection.request.payloads.response.StringResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public abstract class RequestHelper {
    private final @NotNull Payload.Request<?> request;
    private final @Nullable String from;

    public RequestHelper(@NotNull Payload.Request<?> request, @Nullable String from) {
        this.request = request;
        this.from = from;
    }

    @Nullable
    public String from(){
        return this.from;
    }

    @NotNull
    public Payload.Request<?> request() {
        return this.request;
    }

    public void doneExceptionally(@Nullable Throwable throwable) {
        if (throwable != null)
            exception(throwable);
        else
            done();
    }

    public void done() {
        response(VoidResult.INSTANCE);
    }

    public void success() {
        response(BooleanResult.SUCCESS);
    }

    public void failed() {
        response(BooleanResult.FAILED);
    }

    public void exception(@NotNull Throwable throwable) {
        response(new Error(throwable));
    }

    public abstract void response(@NotNull Payload.Response<?> response);

    public void error(@NotNull ResponseError responseError) {
        response(new Error(responseError));
    }

    public void string(@Nullable String response) {
        response(new StringResult(response));
    }

    public void status(@Nullable Boolean status) {
        if(status == Boolean.TRUE)
            success();
        else
            failed();
    }
}

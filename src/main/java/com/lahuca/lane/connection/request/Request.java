/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 25-2-2025 at 23:26 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2025
 */
package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.packet.request.ResponsePacket;
import com.lahuca.lane.connection.request.payloads.response.Error;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * A request is defined by a packet that is expected for which a response is needed.
 * A request and its response are combined using request IDs.
 * When a request is sent over a connection, its response is to be expected to be cast to the expected type.
 * This is only the case when the returned result is {@link ResponsePacket#OK}, otherwise a {@link ResponseErrorException} is thrown with the error.
 * The {@link CompletableFuture} handles the asynchronous response.
 * This {@link CompletableFuture} is canceled when no response is received within a set timeframe: the timeout.
 * As results are frequent of the generic unknown type ?, the result parser is to be used to properly parse the result before sending the future.
 *
 * @param <R> The Payload.Response type.
 * @param <D> The raw data of response.
 */
public class Request<D, R extends Payload.Response<D>> {

    private static final int DEFAULT_TIMEOUT_SECONDS = 3;

    private final long requestId;
    private final long scheduledAt;
    private final @NotNull CompletableFuture<R> futureResult;
    private int timeoutSeconds;

    /**
     * This constructor creates an already successfully completed request.
     * This will set the requestId to minus one.
     * The CompletableFuture is immediately completed.
     *
     * @param result the result of the request.
     */
    public Request(R result) {
        this(-1, System.currentTimeMillis(), CompletableFuture.completedFuture(result));
    }

    /**
     * This constructor creates an already unsuccessfully completed request.
     * This will set the requestId to minus one.
     * The CompletableFuture is immediately failed.
     *
     * @param result the result of the request
     */
    public Request(ResponseErrorException result) {
        this(-1, System.currentTimeMillis(), CompletableFuture.failedFuture(result));
    }

    public Request(long requestId, @NotNull CompletableFuture<R> futureResult) {
        this(requestId, requestId, futureResult);
    }

    public Request(long requestId, long scheduledAt, @NotNull CompletableFuture<R> futureResult) {
        this(requestId, scheduledAt, futureResult, DEFAULT_TIMEOUT_SECONDS);
    }

    public Request(long requestId, @NotNull CompletableFuture<R> futureResult, int timeoutSeconds) {
        this(requestId, requestId, futureResult, timeoutSeconds);
    }

    public Request(long requestId, long scheduledAt, @NonNull CompletableFuture<R> futureResult, int timeoutSeconds) {
        this.requestId = requestId;
        this.scheduledAt = scheduledAt;
        this.futureResult = futureResult;
        if (timeoutSeconds <= 0) timeoutSeconds = 1;
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * The request ID tied to this request.
     *
     * @return The request ID.
     */
    public long getRequestId() {
        return requestId;
    }

    /**
     * The time provided by {@link System#currentTimeMillis()} when this request was scheduled.
     *
     * @return The time of schedule.
     */
    public long getScheduledAt() {
        return scheduledAt;
    }

    /**
     * Parses the result type using the parsing function then completes the future.
     * When the result parsing has caused an exception while casting, the future is completed exceptionally.
     *
     * @param response The input generic response.
     * @return {@code true} if this invocation caused the CompletableFuture
     * to transition to a completed state, else {@code false}
     */
    @SuppressWarnings("unchecked")
    public boolean parsedComplete(@NotNull Payload.Response<?> response) {
        if (response instanceof Error error)
            return futureResult.completeExceptionally(error.exception());

        try {
            return futureResult.complete((R) response);
        } catch (Exception e) {
            return futureResult.completeExceptionally(e);
        }
    }

    /**
     * Gets the number of seconds this request will time out after it has been scheduled.
     *
     * @return The timeout seconds.
     */
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    /**
     * Sets the number of seconds this request will time out after it has been scheduled.
     * Beware that by setting this to a value that would timeout this request, the canceled state in the {@link CompletableFuture} is not immediately set.
     *
     * @param timeoutSeconds The timeout seconds.
     */
    public void setTimeoutSeconds(int timeoutSeconds) {
        if (timeoutSeconds <= 0) return;
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * Returns whether this request is timed out determined by the number of seconds it is defined to timeout for.
     *
     * @return True when the request is timed out, false otherwise.
     */
    public boolean isTimedOut() {
        long timeOutTime = getScheduledAt() + getTimeoutSeconds() * 1000L;
        return System.currentTimeMillis() >= timeOutTime;
    }

    /**
     * The future containing the data of result.
     *
     * @return The future.
     */
    @NotNull
    public CompletableFuture<D> getResult() {
        return futureResult.thenApply(Payload.Response::data);
    }

    @NotNull
    public CompletableFuture<Optional<D>> getOptionalResult() {
        return getResult().thenApply(Optional::ofNullable);
    }

    /**
     * The future containing the result.
     *
     * @return The future.
     */
    @NotNull
    public CompletableFuture<R> getRawResult() {
        return futureResult;
    }

}

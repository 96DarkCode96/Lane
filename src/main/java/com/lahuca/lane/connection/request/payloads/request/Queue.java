package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.queue.QueueRequestParameters;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record Queue(@NotNull UUID player, @NotNull QueueRequestParameters parameters) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, Queue> CODEC = Codec.composite(
            Codecs.UUID, Queue::player,
            QueueRequestParameters.CODEC, Queue::parameters,
            Queue::new
    );

    @Override
    public @NotNull PayloadType<? extends Request<?>> type() {
        return PayloadTypes.Request.QUEUE;
    }

}
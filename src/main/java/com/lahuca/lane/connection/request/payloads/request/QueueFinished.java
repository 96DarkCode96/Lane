package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record QueueFinished(@NotNull UUID player, @Nullable Long gameId) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, QueueFinished> CODEC = Codec.composite(
            Codecs.UUID, QueueFinished::player,
            Codecs.NULL_LONG, QueueFinished::gameId,
            QueueFinished::new
    );

    @Override
    public @NotNull PayloadType<? extends Request<?>> type() {
        return PayloadTypes.Request.QUEUE_FINISHED;
    }

}
package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.queue.QueueRequestParameter;
import com.lahuca.lane.queue.QueueType;
import com.lahuca.lane.records.PlayerRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record InstanceJoin(@NotNull PlayerRecord player, @NotNull QueueType queueType,
                           @NotNull QueueRequestParameter parameter, @Nullable Long gameId) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, InstanceJoin> CODEC = Codec.composite(
            PlayerRecord.CODEC, InstanceJoin::player,
            Codecs.enumeration(QueueType.class), InstanceJoin::queueType,
            QueueRequestParameter.CODEC, InstanceJoin::parameter,
            Codecs.NULL_LONG, InstanceJoin::gameId,
            InstanceJoin::new
    );

    @Override
    public @NotNull PayloadType<? extends Payload> type() {
        return PayloadTypes.Request.INSTANCE_JOIN;
    }

}
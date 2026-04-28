package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.records.GameRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record GameStatusUpdate(@NotNull GameRecord state) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, GameStatusUpdate> CODEC = Codec.composite(
            GameRecord.CODEC, GameStatusUpdate::state,
            GameStatusUpdate::new
    );

    @Override
    public @NotNull PayloadType<? extends Payload> type() {
        return PayloadTypes.Request.GAME_STATUS_UPDATE;
    }

}
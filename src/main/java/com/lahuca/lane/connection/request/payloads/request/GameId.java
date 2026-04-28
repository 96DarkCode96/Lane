package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.LongResult;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public final class GameId implements Payload.Request<LongResult> {

    public static final @NotNull GameId INSTANCE = new GameId();
    public static final @NotNull Codec<ByteBuf, GameId> CODEC = Codecs.unit(INSTANCE);

    private GameId() {
    }

    @Override
    public @NotNull PayloadType<? extends Payload> type() {
        return PayloadTypes.Request.GAME_ID;
    }
}
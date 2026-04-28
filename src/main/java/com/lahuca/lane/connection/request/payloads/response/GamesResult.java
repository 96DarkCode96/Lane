package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.records.GameRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record GamesResult(@NotNull List<GameRecord> data) implements Payload.Response<List<GameRecord>> {

    public static final @NotNull Codec<ByteBuf, GamesResult> CODEC = Codec.composite(
            Codecs.list(GameRecord.CODEC), GamesResult::data,
            GamesResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.GAMES;
    }

}
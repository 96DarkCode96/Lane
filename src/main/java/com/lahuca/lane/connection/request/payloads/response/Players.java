package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.records.PlayerRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record Players(@NotNull List<PlayerRecord> data) implements Payload.Response<List<PlayerRecord>> {

    public static final @NotNull Codec<ByteBuf, Players> CODEC = Codec.composite(
            Codecs.list(PlayerRecord.CODEC), Players::data,
            Players::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.PLAYERS;
    }

}
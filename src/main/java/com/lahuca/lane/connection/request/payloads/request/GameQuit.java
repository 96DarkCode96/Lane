package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record GameQuit(@NotNull UUID player) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, GameQuit> CODEC = Codec.composite(
            Codecs.UUID, GameQuit::player,
            GameQuit::new
    );

    @Override
    public @NotNull PayloadType<? extends Payload> type() {
        return PayloadTypes.Request.GAME_QUIT;
    }

}
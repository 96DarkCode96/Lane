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
public record SetPlayerNickname(@NotNull UUID uuid, @Nullable String nickname) implements Payload.Request<VoidResult> {

    public static final @NotNull Codec<ByteBuf, SetPlayerNickname> CODEC = Codec.composite(
            Codecs.UUID, SetPlayerNickname::uuid,
            Codecs.nullable(Codecs.PLAYER_NAME), SetPlayerNickname::nickname,
            SetPlayerNickname::new
    );

    @Override
    public @NotNull PayloadType<? extends Payload> type() {
        return PayloadTypes.Request.SET_PLAYER_NICKNAME;
    }

}
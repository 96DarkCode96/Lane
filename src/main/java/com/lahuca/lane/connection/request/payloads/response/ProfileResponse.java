package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.records.ProfileRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record ProfileResponse(@Nullable ProfileRecord data) implements Payload.Response<ProfileRecord> {

    public static final @NotNull Codec<ByteBuf, ProfileResponse> CODEC = Codec.composite(
            Codecs.nullable(ProfileRecord.CODEC), ProfileResponse::data,
            ProfileResponse::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.PROFILE;
    }

}
package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.records.RelationshipRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record Relationship(@Nullable RelationshipRecord data) implements Payload.Response<RelationshipRecord> {

    public static final @NotNull Codec<ByteBuf, Relationship> CODEC = Codec.composite(
            Codecs.nullable(RelationshipRecord.CODEC), Relationship::data,
            Relationship::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.RELATIONSHIP;
    }

}
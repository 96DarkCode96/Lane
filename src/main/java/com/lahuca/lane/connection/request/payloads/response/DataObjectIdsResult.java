package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.data.DataObjectId;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record DataObjectIdsResult(@NotNull List<DataObjectId> data) implements Payload.Response<List<DataObjectId>> {

    public static final @NotNull Codec<ByteBuf, DataObjectIdsResult> CODEC = Codec.composite(
            Codecs.list(DataObjectId.CODEC), DataObjectIdsResult::data,
            DataObjectIdsResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.DATA_OBJECT_IDS;
    }

}
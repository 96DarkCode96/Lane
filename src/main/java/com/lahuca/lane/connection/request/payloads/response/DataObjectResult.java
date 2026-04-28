package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.data.DataObject;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record DataObjectResult(@Nullable DataObject data) implements Payload.Response<DataObject> {

    public static final @NotNull Codec<ByteBuf, DataObjectResult> CODEC = Codec.composite(
            Codecs.nullable(DataObject.CODEC), DataObjectResult::data,
            DataObjectResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.DATA_OBJECT;
    }

}
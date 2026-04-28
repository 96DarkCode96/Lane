package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.records.InstanceRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record InstancesResult(@NotNull List<InstanceRecord> data) implements Payload.Response<List<InstanceRecord>> {

    public static final @NotNull Codec<ByteBuf, InstancesResult> CODEC = Codec.composite(
            Codecs.list(InstanceRecord.CODEC), InstancesResult::data,
            InstancesResult::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.INSTANCES;
    }

}
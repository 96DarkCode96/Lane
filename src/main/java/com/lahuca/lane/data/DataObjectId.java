package com.lahuca.lane.data;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Holder for the ID of a data object.
 * This can be used to point to data objects.
 *
 * @param relationalId the relational part of the ID, can be null.
 * @param id           the id.
 */
public record DataObjectId(@Nullable RelationalId relationalId, @Nullable String id) {

    public static final @NotNull Codec<ByteBuf, DataObjectId> CODEC = Codec.composite(
            Codecs.nullable(RelationalId.CODEC), DataObjectId::relationalId,
            Codecs.NULL_STRING, DataObjectId::id,
            DataObjectId::new
    );

    public DataObjectId(String type, String relationalId, String id) {
        this(new RelationalId(type, relationalId), id);
    }

    public DataObjectId(String id) {
        this(null, id);
    }

    public boolean isRelational() {
        return relationalId != null && relationalId.type() != null && relationalId.id() != null;
    }

}

package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/**
 * @author _Neko1
 * @date 19.03.2024
 **/
public record RelationshipRecord(@Nullable Long relationshipId, @NotNull Set<UUID> players) {
    public static final @NotNull Codec<ByteBuf, RelationshipRecord> CODEC = Codec.composite(
            Codecs.NULL_LONG, RelationshipRecord::relationshipId,
            Codecs.set(Codecs.UUID), RelationshipRecord::players,
            RelationshipRecord::new
    );
}

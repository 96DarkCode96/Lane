package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public record QueueTypeRecord(@NotNull Set<UUID> uuids, boolean joinable, int maxSlots, boolean kickable) {
    public static final @NotNull Codec<ByteBuf, QueueTypeRecord> CODEC = Codec.composite(
            Codecs.set(Codecs.UUID), QueueTypeRecord::uuids,
            Codecs.BOOL, QueueTypeRecord::joinable,
            Codecs.VAR_INT, QueueTypeRecord::maxSlots,
            Codecs.BOOL, QueueTypeRecord::kickable,
            QueueTypeRecord::new
    );
}

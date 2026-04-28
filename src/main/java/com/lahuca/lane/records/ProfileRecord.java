package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.data.profile.ProfileType;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public record ProfileRecord(@NotNull UUID id, @NotNull ProfileType type, @NotNull Set<UUID> superProfiles,
                            @NotNull Map<String, Map<UUID, Boolean>> subProfiles) {
    public static final @NotNull Codec<ByteBuf, ProfileRecord> CODEC = Codec.composite(
            Codecs.UUID, ProfileRecord::id,
            Codecs.enumeration(ProfileType.class), ProfileRecord::type,
            Codecs.set(Codecs.UUID), ProfileRecord::superProfiles,
            Codecs.map(Codecs.STRING, Codecs.map(Codecs.UUID, Codecs.BOOL)), ProfileRecord::subProfiles,
            ProfileRecord::new
    );
}

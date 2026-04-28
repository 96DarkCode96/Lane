package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * @author _Neko1
 * @date 19.03.2024
 **/
public record PartyRecord(long partyId, @NotNull UUID owner, @NotNull Set<UUID> players, boolean invitationsOnly,
                          long creationTimestamp, @NotNull Set<UUID> unmodifiableInvitations) {

    public static final @NotNull Codec<ByteBuf, PartyRecord> CODEC = Codec.composite(
            Codecs.LONG, PartyRecord::partyId,
            Codecs.UUID, PartyRecord::owner,
            Codecs.set(Codecs.UUID), PartyRecord::players,
            Codecs.BOOL, PartyRecord::invitationsOnly,
            Codecs.LONG, PartyRecord::creationTimestamp,
            Codecs.set(Codecs.UUID), PartyRecord::unmodifiableInvitations,
            PartyRecord::new
    );

}
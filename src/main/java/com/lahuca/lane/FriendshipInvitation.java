package com.lahuca.lane;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.records.RecordConverter;
import com.lahuca.lane.records.RelationshipRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * This record is for the Friendship invites, storing the NetworkProfileUUIDs.
 *
 * @param requester the requester NetworkProfileUUID
 * @param invited   the invited NetworkProfileUUID
 */
public record FriendshipInvitation(@NotNull UUID requester, @NotNull UUID invited) implements RecordConverter<RelationshipRecord> {

    public static final @NotNull Codec<ByteBuf, FriendshipInvitation> CODEC = Codec.composite(
            Codecs.UUID, FriendshipInvitation::requester,
            Codecs.UUID, FriendshipInvitation::invited,
            FriendshipInvitation::new
    );

    @Override
    public RelationshipRecord convertRecord() {
        return new RelationshipRecord(null, Set.of(requester, invited));
    }

}
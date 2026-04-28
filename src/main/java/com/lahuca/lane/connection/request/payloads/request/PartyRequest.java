package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.BooleanResult;
import com.lahuca.lane.connection.request.payloads.response.PartyResponse;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public interface PartyRequest<T extends Payload.Response<?>> extends Payload.Request<T> {
    /**
     * Payload for creating a party.
     *
     * @param player the player/owner to create the party for
     */
    record Create(@NotNull UUID player) implements PartyRequest<PartyResponse> {
        public static final Codec<ByteBuf, Create> CODEC = Codec.composite(
                Codecs.UUID, Create::player,
                Create::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_CREATE;
        }
    }

    /**
     * Payload for accepting an invitation of a party.
     *
     * @param partyId the party ID
     * @param player  the player to accept
     */
    record AcceptInvitation(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, AcceptInvitation> CODEC = Codec.composite(
                Codecs.LONG, AcceptInvitation::partyId,
                Codecs.UUID, AcceptInvitation::player,
                AcceptInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_ACCEPT_INVITATION;
        }
    }

    /**
     * Payload for invitation of a party.
     *
     * @param partyId the party ID
     * @param player  the player to invite
     */
    record AddInvitation(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, AddInvitation> CODEC = Codec.composite(
                Codecs.LONG, AddInvitation::partyId,
                Codecs.UUID, AddInvitation::player,
                AddInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_ADD_INVITATION;
        }
    }

    /**
     * Payload for denying an invitation of a party.
     *
     * @param partyId the party ID
     * @param player  the player to deny
     */
    record DenyInvitation(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, DenyInvitation> CODEC = Codec.composite(
                Codecs.LONG, DenyInvitation::partyId,
                Codecs.UUID, DenyInvitation::player,
                DenyInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_DENY_INVITATION;
        }
    }

    /**
     * Payload for retrieving a party.
     *
     * @param partyId the party ID
     */
    record Get(long partyId) implements PartyRequest<PartyResponse> {
        public static final Codec<ByteBuf, Get> CODEC = Codec.composite(
                Codecs.LONG, Get::partyId,
                Get::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_GET;
        }
    }

    /**
     * Payload for retrieving a party by player UUID.
     *
     * @param player         the player UUID
     * @param createIfNeeded whether to create a party if it does not exist
     */
    record GetPlayerParty(@NotNull UUID player, boolean createIfNeeded) implements PartyRequest<PartyResponse> {
        public static final Codec<ByteBuf, GetPlayerParty> CODEC = Codec.composite(
                Codecs.UUID, GetPlayerParty::player,
                Codecs.BOOL, GetPlayerParty::createIfNeeded,
                GetPlayerParty::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_GET_BY_PLAYER;
        }
    }

    /**
     * Payload for disbanding a party.
     *
     * @param partyId the party ID
     */
    record Disband(long partyId) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, Disband> CODEC = Codec.composite(
                Codecs.LONG, Disband::partyId,
                Disband::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_DISBAND;
        }
    }

    /**
     * Payload for joining a player of a party.
     *
     * @param partyId the party ID
     * @param player  the player to join
     */
    record JoinPlayer(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, JoinPlayer> CODEC = Codec.composite(
                Codecs.LONG, JoinPlayer::partyId,
                Codecs.UUID, JoinPlayer::player,
                JoinPlayer::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_JOIN_PLAYER;
        }
    }

    /**
     * Payload for removing a player of a party.
     *
     * @param partyId the party ID
     * @param player  the player to remove
     */
    record RemovePlayer(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, RemovePlayer> CODEC = Codec.composite(
                Codecs.LONG, RemovePlayer::partyId,
                Codecs.UUID, RemovePlayer::player,
                RemovePlayer::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_REMOVE_PLAYER;
        }
    }

    /**
     * Payload for setting invitations only of a party.
     *
     * @param partyId         the party ID
     * @param invitationsOnly the value to set
     */
    record SetInvitationsOnly(long partyId, boolean invitationsOnly) implements PartyRequest<VoidResult> {
        public static final Codec<ByteBuf, SetInvitationsOnly> CODEC = Codec.composite(
                Codecs.LONG, SetInvitationsOnly::partyId,
                Codecs.BOOL, SetInvitationsOnly::invitationsOnly,
                SetInvitationsOnly::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_ONLY_INVITATION;
        }
    }

    /**
     * Payload for setting the owner of a party.
     *
     * @param partyId the party ID
     * @param player  the player to set as owner
     */
    record SetOwner(long partyId, @NotNull UUID player) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, SetOwner> CODEC = Codec.composite(
                Codecs.LONG, SetOwner::partyId,
                Codecs.UUID, SetOwner::player,
                SetOwner::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_SET_OWNER;
        }
    }

    /**
     * Payload for warping a party.
     *
     * @param partyId the party ID
     */
    record Warp(long partyId) implements PartyRequest<BooleanResult> {
        public static final Codec<ByteBuf, Warp> CODEC = Codec.composite(
                Codecs.LONG, Warp::partyId,
                Warp::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.PARTY_WARP;
        }
    }
}

package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.FriendshipInvitation;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.*;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public interface FriendRequest<T extends Payload.Response<?>> extends Payload.Request<T> {

    record GetInvitations(@NotNull UUID player, boolean includeRequester,
                          boolean includeInvited) implements FriendRequest<FriendshipInvitations> {

        public static final @NotNull Codec<ByteBuf, GetInvitations> CODEC = Codec.composite(
                Codecs.UUID, GetInvitations::player,
                Codecs.BOOL, GetInvitations::includeRequester,
                Codecs.BOOL, GetInvitations::includeInvited,
                GetInvitations::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.GET_FRIEND_INVITATIONS;
        }

    }

    record ContainsInvitation(@NotNull FriendshipInvitation invitation) implements FriendRequest<StringResult> {

        public static final @NotNull Codec<ByteBuf, ContainsInvitation> CODEC = Codec.composite(
                FriendshipInvitation.CODEC, ContainsInvitation::invitation,
                ContainsInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.CONTAINS_FRIEND_INVITATION;
        }

    }

    record InvalidateInvitation(@NotNull FriendshipInvitation invitation) implements FriendRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, InvalidateInvitation> CODEC = Codec.composite(
                FriendshipInvitation.CODEC, InvalidateInvitation::invitation,
                InvalidateInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.INVALIDATE_FRIEND_INVITATION;
        }

    }

    record AcceptInvitation(@NotNull FriendshipInvitation invitation) implements FriendRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, AcceptInvitation> CODEC = Codec.composite(
                FriendshipInvitation.CODEC, AcceptInvitation::invitation,
                AcceptInvitation::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.ACCEPT_FRIEND_INVITATION;
        }

    }

    record Invite(@NotNull FriendshipInvitation invitation, @NotNull String username) implements FriendRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, Invite> CODEC = Codec.composite(
                FriendshipInvitation.CODEC, Invite::invitation,
                Codecs.PLAYER_NAME, Invite::username,
                Invite::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.FRIEND_INVITE;
        }

    }

    record GetFriendship(long friendshipId) implements FriendRequest<Relationship> {

        public static final @NotNull Codec<ByteBuf, GetFriendship> CODEC = Codec.composite(
                Codecs.LONG, GetFriendship::friendshipId,
                GetFriendship::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.GET_FRIENDSHIP;
        }

    }

    record GetFriendships(@NotNull UUID player) implements FriendRequest<Relationships> {

        public static final @NotNull Codec<ByteBuf, GetFriendships> CODEC = Codec.composite(
                Codecs.UUID, GetFriendships::player,
                GetFriendships::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.GET_FRIENDSHIPS;
        }

    }

    record RemoveFriendship(long friendshipId) implements FriendRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, RemoveFriendship> CODEC = Codec.composite(
                Codecs.LONG, RemoveFriendship::friendshipId,
                RemoveFriendship::new
        );

        @Override
        public @NotNull PayloadType<? extends Request<?>> type() {
            return PayloadTypes.Request.REMOVE_FRIENDSHIP;
        }

    }
}

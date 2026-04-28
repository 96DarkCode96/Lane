package com.lahuca.lane.connection.request.payloads.response;

import com.lahuca.lane.FriendshipInvitation;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record FriendshipInvitations(
        @NotNull List<FriendshipInvitation> data) implements Payload.Response<List<FriendshipInvitation>> {

    public static final @NotNull Codec<ByteBuf, FriendshipInvitations> CODEC = Codec.composite(
            Codecs.list(FriendshipInvitation.CODEC), FriendshipInvitations::data,
            FriendshipInvitations::new
    );

    @Override
    public @NotNull PayloadType<? extends Response<?>> type() {
        return PayloadTypes.Response.FRIENDSHIP_INVITATIONS;
    }

}
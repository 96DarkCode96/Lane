package com.lahuca.lane.connection;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.packet.*;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveResponsePacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveRequestPacket;
import com.lahuca.lane.connection.packet.party.*;
import com.lahuca.lane.connection.packet.request.RequestPacket;
import com.lahuca.lane.connection.packet.request.ResponsePacket;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public final class PacketTypes {

    public static final PacketType<ConnectionHandshakePacket> CONNECTION_HANDSHAKE = reg("connection_handshake", ConnectionHandshakePacket.PACKET_CODEC);
    public static final PacketType<KeepAliveRequestPacket> KEEP_ALIVE_REQUEST = reg("keep_alive.request", KeepAliveRequestPacket.PACKET_CODEC);
    public static final PacketType<KeepAliveResponsePacket> KEEP_ALIVE_RESPONSE = reg("keep_alive.response", KeepAliveResponsePacket.PACKET_CODEC);

    public static final PacketType<S2CPartyDisbandPacket> S2C_PARTY_DISBAND = reg("party_disband", S2CPartyDisbandPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyWarpPacket> S2C_PARTY_WARP = reg("party_warp", S2CPartyWarpPacket.PACKET_CODEC);
    public static final PacketType<S2CPartySetOwnerPacket> S2C_PARTY_SET_OWNER = reg("party_set_owner", S2CPartySetOwnerPacket.PACKET_CODEC);
    public static final PacketType<S2CPartySetInvitationsOnlyPacket> S2C_PARTY_SET_INVITATIONS_ONLY = reg("party_set_invitations_only", S2CPartySetInvitationsOnlyPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyJoinPlayerPacket> S2C_PARTY_JOIN_PLAYER = reg("party_join_player", S2CPartyJoinPlayerPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyRemovePlayerPacket> S2C_PARTY_REMOVE_PLAYER = reg("party_remove_player", S2CPartyRemovePlayerPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyAddInvitationPacket> S2C_PARTY_ADD_INVITATION = reg("party_add_invitation", S2CPartyAddInvitationPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyAcceptInvitationPacket> S2C_PARTY_ACCEPT_INVITATION = reg("party_accept_invitation", S2CPartyAcceptInvitationPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyDenyInvitationPacket> S2C_PARTY_DENY_INVITATION = reg("party_deny_invitation", S2CPartyDenyInvitationPacket.PACKET_CODEC);
    public static final PacketType<S2CPartyCreatePacket> S2C_PARTY_CREATE = reg("party_create", S2CPartyCreatePacket.PACKET_CODEC);

    public static final PacketType<PartySubscribePacket> PARTY_SUBSCRIBE = reg("party_subscribe", PartySubscribePacket.PACKET_CODEC);
    public static final PacketType<PartyUnsubscribePacket> PARTY_UNSUBSCRIBE = reg("party_unsubscribe", PartyUnsubscribePacket.PACKET_CODEC);

    public static final PacketType<RequestPacket> REQUEST_PACKET = reg("request", RequestPacket.PACKET_CODEC);
    public static final PacketType<ResponsePacket> RESPONSE_PACKET = reg("response", ResponsePacket.PACKET_CODEC);

    public static final PacketType<InstanceDisconnectPacket> PLAYER_DISCONNECT = reg("player_disconnect", InstanceDisconnectPacket.PACKET_CODEC);
    public static final PacketType<InstanceUpdatePlayerPacket> PLAYER_UPDATE = reg("player_update", InstanceUpdatePlayerPacket.PACKET_CODEC);
    public static final PacketType<QueueCancelledPacket> QUEUE_CANCELLED = reg("queue_cancelled", QueueCancelledPacket.PACKET_CODEC);
    public static final PacketType<InstanceStatusUpdatePacket> INSTANCE_STATUS_UPDATE = reg("instance_status_update", InstanceStatusUpdatePacket.PACKET_CODEC);
    public static final PacketType<SendMessagePacket> SEND_MESSAGE = reg("send_message", SendMessagePacket.PACKET_CODEC);

    private static <T extends Packet> @NotNull PacketType<T> reg(@KeyPattern.Value @NotNull String id, @NotNull Codec<ByteBuf, T> codec) {
        return PacketType.register(Key.key("lane", id), codec);
    }

}

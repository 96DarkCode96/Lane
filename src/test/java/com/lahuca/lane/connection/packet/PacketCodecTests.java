package com.lahuca.lane.connection.packet;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveRequestPacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveResponsePacket;
import com.lahuca.lane.connection.packet.party.*;
import com.lahuca.lane.connection.packet.request.RequestPacket;
import com.lahuca.lane.connection.packet.request.ResponsePacket;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.ResponseError;
import com.lahuca.lane.connection.request.payloads.request.*;
import com.lahuca.lane.connection.request.payloads.request.Queue;
import com.lahuca.lane.connection.request.payloads.response.*;
import com.lahuca.lane.connection.request.payloads.response.Error;
import com.lahuca.lane.data.DataObjectId;
import com.lahuca.lane.data.RelationalId;
import com.lahuca.lane.data.profile.ProfileType;
import com.lahuca.lane.queue.*;
import com.lahuca.lane.records.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Stream;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
class PacketCodecTests {

    static QueueRequest queueRequest = new QueueRequest(QueueRequestReason.NETWORK_JOIN, QueueRequestParameters.lobbyParameters);
    static PlayerRecord playerRecord = new PlayerRecord(UUID.randomUUID(), "player", UUID.randomUUID(), null, queueRequest, "instance-1", 456L, new PlayerStateRecord("stateName", new HashMap<>()), null, 5);
    static QueueTypeRecord queueTypeRecord = new QueueTypeRecord(Set.of(UUID.randomUUID(), UUID.randomUUID()), true, 5, false);
    static GameRecord gameRecord = new GameRecord(
            123456789, "Test-1", "PvP", "Solo", "Unknown",
            Set.of(UUID.randomUUID()), queueTypeRecord, queueTypeRecord, queueTypeRecord, false,
            "Waiting", Map.of("id1", new StatePropertyRecord("id", "test", "value")));
    static InstanceRecord instanceRecord = new InstanceRecord(
            "Lobby-1", "localhost", 25565, "Lobby",
            Set.of(UUID.randomUUID()), queueTypeRecord, queueTypeRecord, queueTypeRecord, true);
    static PartyRecord partyRecord = new PartyRecord(123456789L, UUID.randomUUID(), Set.of(UUID.randomUUID()),
            false, System.currentTimeMillis(), Set.of(UUID.randomUUID()));
    static ProfileRecord profileRecord = new ProfileRecord(UUID.randomUUID(), ProfileType.NETWORK, Set.of(UUID.randomUUID()), Map.of("test", Map.of(UUID.randomUUID(), true)));

    @NotNull
    private static Stream<Arguments> providePacketsForTesting() {

        return Stream.of(
                Arguments.of(new SendMessagePacket(UUID.randomUUID(), Component.text("test - message"))),
                Arguments.of(new KeepAliveRequestPacket(123456789)),
                Arguments.of(new QueueCancelledPacket(UUID.randomUUID(), queueRequest, false)),
                Arguments.of(new KeepAliveResponsePacket(123456789)),
                Arguments.of(new ConnectionHandshakePacket("Lobby-1", System.currentTimeMillis(), "challengeCode")),
                Arguments.of(new ConnectionHandshakePacket("Lobby-1", System.currentTimeMillis(), null)),
                Arguments.of(new InstanceDisconnectPacket(UUID.randomUUID())),
                Arguments.of(new InstanceUpdatePlayerPacket(playerRecord)),
                Arguments.of(new InstanceStatusUpdatePacket(instanceRecord)),
                Arguments.of(new S2CPartyWarpPacket(123456789L)),
                Arguments.of(new S2CPartySetOwnerPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartySetInvitationsOnlyPacket(123456789L, true, partyRecord)),
                Arguments.of(new S2CPartyRemovePlayerPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartyJoinPlayerPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartyDenyInvitationPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartyAddInvitationPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartyAcceptInvitationPacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new S2CPartyCreatePacket(123456789L, UUID.randomUUID(), partyRecord)),
                Arguments.of(new PartySubscribePacket(123456789L)),
                Arguments.of(new PartyUnsubscribePacket(123456789L)),
                Arguments.of(new S2CPartyDisbandPacket(123456789L))
        );
    }

    @NotNull
    private static Stream<Arguments> requestPayloads() {
        return Stream.of(
                Arguments.of(GameId.INSTANCE),
                Arguments.of(new GameQuit(UUID.randomUUID())),
                Arguments.of(new GameShutdown(123456789)),
                Arguments.of(new GameStatusUpdate(gameRecord)),
                Arguments.of(new GetRequest.GetGame(123456789)),
                Arguments.of(GetRequest.GetGames.INSTANCE),
                Arguments.of(new GetRequest.GetPlayer(UUID.randomUUID())),
                Arguments.of(GetRequest.GetPlayers.INSTANCE),
                Arguments.of(new GetRequest.GetInstance("Lobby-1")),
                Arguments.of(GetRequest.GetInstances.INSTANCE),
                Arguments.of(new GetRequest.GetPlayerUsername(UUID.randomUUID())),
                Arguments.of(new ProfileRequest.GetProfileData(UUID.randomUUID())),
                Arguments.of(new ProfileRequest.ResetDelete(UUID.randomUUID(), true)),
                Arguments.of(new ProfileRequest.GetNetworkProfile(UUID.randomUUID())),
                Arguments.of(new ProfileRequest.SetNetworkProfile(UUID.randomUUID(), UUID.randomUUID())),
                Arguments.of(new ProfileRequest.Copy(UUID.randomUUID(), UUID.randomUUID())),
                Arguments.of(new GetRequest.GetPlayerUuid("TestPlayer")),
                Arguments.of(new GetRequest.GetSavedLocale(UUID.randomUUID())),
                Arguments.of(new SetSavedLocale(UUID.randomUUID(), "cs-cz")),
                Arguments.of(new SetPlayerNickname(UUID.randomUUID(), "cs-cz")),
                Arguments.of(new SetPlayerNickname(UUID.randomUUID(), null)),
                Arguments.of(new Queue(UUID.randomUUID(), QueueRequestParameters.lobbyParameters)),
                Arguments.of(new QueueFinished(UUID.randomUUID(), 123456L)),
                Arguments.of(new InstanceJoin(playerRecord, QueueType.ONLINE, QueueRequestParameter.lobbyParameter, 123456789L))
        );
    }

    @NotNull
    private static Stream<Arguments> responsePayloads() {
        return Stream.of(
                Arguments.of(BooleanResult.SUCCESS),
                Arguments.of(BooleanResult.FAILED),
                Arguments.of(VoidResult.INSTANCE),
                Arguments.of(new ProfileResponse(profileRecord)),
                Arguments.of(new ProfilesResponse(List.of(profileRecord))),
                Arguments.of(new PartyResponse(partyRecord)),
                Arguments.of(new GameResult(gameRecord)),
                Arguments.of(new GamesResult(List.of(gameRecord, gameRecord))),
                Arguments.of(new Player(playerRecord)),
                Arguments.of(new Players(List.of(playerRecord, playerRecord))),
                Arguments.of(new InstanceResult(instanceRecord)),
                Arguments.of(new InstancesResult(List.of(instanceRecord, instanceRecord))),
                Arguments.of(new Error(new IllegalStateException("Test exception"))),
                Arguments.of(new Error(ResponseError.INSUFFICIENT_RIGHTS)),
                Arguments.of(new Error(ResponseError.INVALID_ID, "Invalid id of 10")),
                Arguments.of(new Error("This is a message of unknown error")),
                Arguments.of(new StringResult("Test data")),
                Arguments.of(new LongResult(50L)),
                Arguments.of(new UUIDResult(UUID.randomUUID())),
                Arguments.of(new DataObjectIdsResult(List.of(
                        new DataObjectId(RelationalId.Profiles(UUID.randomUUID()), "Test1"),
                        new DataObjectId(RelationalId.Players(UUID.randomUUID()), "Test2")
                )))
        );
    }

    @ParameterizedTest(name = "Testing Codec for {0}")
    @MethodSource("providePacketsForTesting")
    void testSymmetricEncoding(@NotNull Packet originalPacket) {
        ByteBuf buf = Unpooled.buffer();

        try {
            PacketType.getPacketCodec().encode(buf, originalPacket);
            Packet decodedPacket = PacketType.getPacketCodec().decode(buf);
            Assertions.assertEquals(originalPacket, decodedPacket, "Decoded packet does not match original");
            Assertions.assertEquals(0, buf.readableBytes(), "Buffer has unread bytes after decoding");
        } finally {
            buf.release();
        }
    }

    @ParameterizedTest(name = "Testing Request Payload: {0}")
    @MethodSource("requestPayloads")
    void testRequestPayload(@NotNull Payload.Request<?> originalPayload) {
        ByteBuf buf = Unpooled.buffer();

        try {
            RequestPacket packet = new RequestPacket(1, originalPayload);
            PacketType.getPacketCodec().encode(buf, packet);
            Packet decodedPacket = PacketType.getPacketCodec().decode(buf);

            Assertions.assertEquals(packet, decodedPacket, "Decoded packet does not match original");
            Assertions.assertEquals(0, buf.readableBytes(), "Buffer has unread bytes after decoding");
        } finally {
            buf.release();
        }
    }

    @ParameterizedTest(name = "Testing Response Payload: {0}")
    @MethodSource("responsePayloads")
    void testResponsePayload(@NotNull Payload.Response<?> originalPayload) {
        ByteBuf buf = Unpooled.buffer();

        try {
            ResponsePacket packet = new ResponsePacket(1, originalPayload);
            PacketType.getPacketCodec().encode(buf, packet);
            Packet decodedPacket = PacketType.getPacketCodec().decode(buf);

            Assertions.assertEquals(packet, decodedPacket, "Decoded packet does not match original");
            Assertions.assertEquals(0, buf.readableBytes(), "Buffer has unread bytes after decoding");
        } finally {
            buf.release();
        }
    }


}
package com.lahuca.lane.connection.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.request.payloads.request.*;
import com.lahuca.lane.connection.request.payloads.response.*;
import com.lahuca.lane.connection.request.payloads.response.Error;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public final class PayloadTypes {

    public static class Request {
        public static final PayloadType<GameShutdown> GAME_SHUTDOWN = request("game.shutdown", GameShutdown.CODEC);
        public static final PayloadType<GameId> GAME_ID = request("game.id", GameId.CODEC);
        public static final PayloadType<GameStatusUpdate> GAME_STATUS_UPDATE = request("game.status_update", GameStatusUpdate.CODEC);
        public static final PayloadType<GameQuit> GAME_QUIT = request("game.quit", GameQuit.CODEC);

        public static final PayloadType<Queue> QUEUE = request("queue", Queue.CODEC);
        public static final PayloadType<QueueFinished> QUEUE_FINISHED = request("queue.finished", QueueFinished.CODEC);
        public static final PayloadType<InstanceJoin> INSTANCE_JOIN = request("instance.join", InstanceJoin.CODEC);

        public static final PayloadType<GetRequest.GetPlayerUsername> GET_PLAYER_USERNAME = request("get.player.username", GetRequest.GetPlayerUsername.CODEC);
        public static final PayloadType<GetRequest.GetPlayerUuid> GET_PLAYER_UUID = request("get.player.uuid", GetRequest.GetPlayerUuid.CODEC);

        public static final PayloadType<GetRequest.GetPlayer> GET_PLAYER = request("get.player", GetRequest.GetPlayer.CODEC);
        public static final PayloadType<GetRequest.GetPlayers> GET_PLAYERS = request("get.players", GetRequest.GetPlayers.CODEC);
        public static final PayloadType<GetRequest.GetInstance> GET_INSTANCE = request("get.instance", GetRequest.GetInstance.CODEC);
        public static final PayloadType<GetRequest.GetInstances> GET_INSTANCES = request("get.instances", GetRequest.GetInstances.CODEC);
        public static final PayloadType<GetRequest.GetGame> GET_GAME = request("get.game", GetRequest.GetGame.CODEC);
        public static final PayloadType<GetRequest.GetGames> GET_GAMES = request("get.games", GetRequest.GetGames.CODEC);

        public static final PayloadType<FriendRequest.GetInvitations> GET_FRIEND_INVITATIONS = request("friend.get_invitations", FriendRequest.GetInvitations.CODEC);
        public static final PayloadType<FriendRequest.ContainsInvitation> CONTAINS_FRIEND_INVITATION = request("friend.contains_invitation", FriendRequest.ContainsInvitation.CODEC);
        public static final PayloadType<FriendRequest.InvalidateInvitation> INVALIDATE_FRIEND_INVITATION = request("friend.invalidate_invitation", FriendRequest.InvalidateInvitation.CODEC);
        public static final PayloadType<FriendRequest.AcceptInvitation> ACCEPT_FRIEND_INVITATION = request("friend.accept_invitation", FriendRequest.AcceptInvitation.CODEC);
        public static final PayloadType<FriendRequest.GetFriendship> GET_FRIENDSHIP = request("friend.get_friendship", FriendRequest.GetFriendship.CODEC);
        public static final PayloadType<FriendRequest.GetFriendships> GET_FRIENDSHIPS = request("friend.get_friendships", FriendRequest.GetFriendships.CODEC);
        public static final PayloadType<FriendRequest.RemoveFriendship> REMOVE_FRIENDSHIP = request("friend.remove_friendship", FriendRequest.RemoveFriendship.CODEC);
        public static final PayloadType<FriendRequest.Invite> FRIEND_INVITE = request("friend.invite", FriendRequest.Invite.CODEC);

        public static final PayloadType<ProfileRequest.GetProfileData> GET_PROFILE_DATA = request("profile.get_data", ProfileRequest.GetProfileData.CODEC);
        public static final PayloadType<ProfileRequest.CreateNew> CREATE_PROFILE = request("profile.create", ProfileRequest.CreateNew.CODEC);
        public static final PayloadType<ProfileRequest.CreateSubProfile> CREATE_SUB_PROFILE = request("profile.create_sub", ProfileRequest.CreateSubProfile.CODEC);
        public static final PayloadType<ProfileRequest.AddSubProfile> ADD_SUB_PROFILE = request("profile.add_sub", ProfileRequest.AddSubProfile.CODEC);
        public static final PayloadType<ProfileRequest.RemoveSubProfile> REMOVE_SUB_PROFILE = request("profile.remove_sub", ProfileRequest.RemoveSubProfile.CODEC);

        public static final PayloadType<ProfileRequest.ResetDelete> RESET_DELETE_PROFILE = request("profile.reset_delete", ProfileRequest.ResetDelete.CODEC);
        public static final PayloadType<ProfileRequest.Copy> COPY_PROFILE = request("profile.copy", ProfileRequest.Copy.CODEC);
        public static final PayloadType<ProfileRequest.SetNetworkProfile> SET_PLAYER_NETWORK_PROFILE = request("set.player.network_profile", ProfileRequest.SetNetworkProfile.CODEC);
        public static final PayloadType<ProfileRequest.GetNetworkProfile> GET_PLAYER_NETWORK_PROFILE = request("get.player.network_profile", ProfileRequest.GetNetworkProfile.CODEC);

        public static final PayloadType<GetRequest.GetSavedLocale> GET_SAVED_LOCALE = request("get.saved_locale", GetRequest.GetSavedLocale.CODEC);
        public static final PayloadType<SetSavedLocale> SET_SAVED_LOCALE = request("set.saved_locale", SetSavedLocale.CODEC);
        public static final PayloadType<SetPlayerNickname> SET_PLAYER_NICKNAME = request("set.player_nickname", SetPlayerNickname.CODEC);

        public static final PayloadType<DataObjectRequest.Copy> DATA_OBJECT_COPY = request("data_object.copy", DataObjectRequest.Copy.CODEC);
        public static final PayloadType<DataObjectRequest.Write> DATA_OBJECT_WRITE = request("data_object.write", DataObjectRequest.Write.CODEC);
        public static final PayloadType<DataObjectRequest.Read> DATA_OBJECT_READ = request("data_object.read", DataObjectRequest.Read.CODEC);
        public static final PayloadType<DataObjectRequest.Remove> DATA_OBJECT_REMOVE = request("data_object.remove", DataObjectRequest.Remove.CODEC);
        public static final PayloadType<DataObjectRequest.ListIds> DATA_OBJECT_LIST_IDS = request("data_object.list.ids", DataObjectRequest.ListIds.CODEC);
        public static final PayloadType<DataObjectRequest.ListAll> DATA_OBJECT_LIST_ALL = request("data_object.list.all", DataObjectRequest.ListAll.CODEC);

        public static final PayloadType<PartyRequest.Create> PARTY_CREATE = request("party.create", PartyRequest.Create.CODEC);
        public static final PayloadType<PartyRequest.AcceptInvitation> PARTY_ACCEPT_INVITATION = request("party.accept_invitation", PartyRequest.AcceptInvitation.CODEC);
        public static final PayloadType<PartyRequest.AddInvitation> PARTY_ADD_INVITATION = request("party.add_invitation", PartyRequest.AddInvitation.CODEC);
        public static final PayloadType<PartyRequest.DenyInvitation> PARTY_DENY_INVITATION = request("party.deny_invitation", PartyRequest.DenyInvitation.CODEC);
        public static final PayloadType<PartyRequest.SetInvitationsOnly> PARTY_ONLY_INVITATION = request("party.set_only_invitation", PartyRequest.SetInvitationsOnly.CODEC);
        public static final PayloadType<PartyRequest.Disband> PARTY_DISBAND = request("party.disband", PartyRequest.Disband.CODEC);
        public static final PayloadType<PartyRequest.JoinPlayer> PARTY_JOIN_PLAYER = request("party.player.join", PartyRequest.JoinPlayer.CODEC);
        public static final PayloadType<PartyRequest.RemovePlayer> PARTY_REMOVE_PLAYER = request("party.player.remove", PartyRequest.RemovePlayer.CODEC);
        public static final PayloadType<PartyRequest.SetOwner> PARTY_SET_OWNER = request("party.set_owner", PartyRequest.SetOwner.CODEC);
        public static final PayloadType<PartyRequest.Warp> PARTY_WARP = request("party.warp", PartyRequest.Warp.CODEC);
        public static final PayloadType<PartyRequest.Get> PARTY_GET = request("party.get", PartyRequest.Get.CODEC);
        public static final PayloadType<PartyRequest.GetPlayerParty> PARTY_GET_BY_PLAYER = request("party.get_by_player", PartyRequest.GetPlayerParty.CODEC);

        private static <T extends Payload.Request<?>> @NotNull PayloadType<T> request(@KeyPattern.Value @NotNull String id, @NotNull Codec<ByteBuf, T> codec) {
            return PayloadFlow.REQUEST.register(Key.key("lane", id), codec);
        }
    }

    public static class Response {
        public static final PayloadType<VoidResult> VOID = response("void", VoidResult.CODEC);
        public static final PayloadType<Error> ERROR = response("error", Error.CODEC);
        public static final PayloadType<BooleanResult> BOOLEAN = response("bool", BooleanResult.CODEC);
        public static final PayloadType<StringResult> STRING = response("string", StringResult.CODEC);
        public static final PayloadType<LongResult> LONG = response("long", LongResult.CODEC);
        public static final PayloadType<UUIDResult> UUID = response("uuid", UUIDResult.CODEC);
        public static final PayloadType<Player> PLAYER = response("player", Player.CODEC);
        public static final PayloadType<Players> PLAYERS = response("players", Players.CODEC);
        public static final PayloadType<InstanceResult> INSTANCE = response("instance", InstanceResult.CODEC);
        public static final PayloadType<InstancesResult> INSTANCES = response("instances", InstancesResult.CODEC);
        public static final PayloadType<GameResult> GAME = response("game", GameResult.CODEC);
        public static final PayloadType<GamesResult> GAMES = response("games", GamesResult.CODEC);
        public static final PayloadType<ProfileResponse> PROFILE = response("profile", ProfileResponse.CODEC);
        public static final PayloadType<ProfilesResponse> PROFILES = response("profiles", ProfilesResponse.CODEC);
        public static final PayloadType<Relationship> RELATIONSHIP = response("relationship", Relationship.CODEC);
        public static final PayloadType<Relationships> RELATIONSHIPS = response("relationships", Relationships.CODEC);
        public static final PayloadType<PartyResponse> PARTY = response("party", PartyResponse.CODEC);
        public static final PayloadType<FriendshipInvitations> FRIENDSHIP_INVITATIONS = response("friendship_invitations", FriendshipInvitations.CODEC);
        public static final PayloadType<DataObjectResult> DATA_OBJECT = response("data_object", DataObjectResult.CODEC);
        public static final PayloadType<DataObjectsResult> DATA_OBJECTS = response("data_objects", DataObjectsResult.CODEC);
        public static final PayloadType<DataObjectIdsResult> DATA_OBJECT_IDS = response("data_object_ids", DataObjectIdsResult.CODEC);

        private static <T extends Payload.Response<?>> @NotNull PayloadType<T> response(@KeyPattern.Value @NotNull String id, @NotNull Codec<ByteBuf, T> codec) {
            return PayloadFlow.RESPONSE.register(Key.key("lane", id), codec);
        }
    }
}

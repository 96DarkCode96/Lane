package com.lahuca.lanecontroller;

import com.lahuca.lane.FriendshipInvitation;
import com.lahuca.lane.LanePlayerState;
import com.lahuca.lane.LaneStateProperty;
import com.lahuca.lane.connection.Connection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.InstanceStatusUpdatePacket;
import com.lahuca.lane.connection.packet.SendMessagePacket;
import com.lahuca.lane.connection.packet.party.PartySubscribePacket;
import com.lahuca.lane.connection.packet.party.PartyUnsubscribePacket;
import com.lahuca.lane.connection.request.RequestHelper;
import com.lahuca.lane.connection.request.ResponseError;
import com.lahuca.lane.connection.request.payloads.request.*;
import com.lahuca.lane.connection.request.payloads.request.Queue;
import com.lahuca.lane.connection.request.payloads.response.*;
import com.lahuca.lane.data.manager.DataManager;
import com.lahuca.lane.data.profile.ProfileData;
import com.lahuca.lane.queue.QueueRequest;
import com.lahuca.lane.queue.QueueRequestParameters;
import com.lahuca.lane.queue.QueueRequestReason;
import com.lahuca.lane.records.GameRecord;
import com.lahuca.lane.records.InstanceRecord;
import com.lahuca.lane.records.PlayerRecord;
import com.lahuca.lane.records.RelationshipRecord;
import com.lahuca.lanecontroller.events.InstanceRegisterEvent;
import com.lahuca.lanecontroller.events.QueueFinishedEvent;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class ControllerInputPacket implements PacketListener {

    private final @NotNull Controller controller;
    private final @NotNull DataManager dataManager;

    private final Map<Long, ControllerGame> games; // Games are only registered because of instances
    private final Map<String, ControllerLaneInstance> instances; // Additional data for the instances

    public ControllerInputPacket(@NotNull Controller controller, @NotNull DataManager dataManager, Map<Long, ControllerGame> games, Map<String, ControllerLaneInstance> instances) {
        this.controller = controller;
        this.dataManager = dataManager;
        this.games = games;
        this.instances = instances;
    }

    @NotNull
    private static Optional<ControllerPlayer> getPlayer(UUID uuid) {
        return Controller.getPlayer(uuid);
    }

    @NotNull
    private Optional<ControllerGame> getGame(long id) {
        return controller.getGame(id);
    }

    @NotNull
    private ControllerDataManager getDataManager() {
        return controller.getDataManager();
    }

    @NotNull
    private ControllerPlayerManager getPlayerManager() {
        return controller.getPlayerManager();
    }

    @NotNull
    private ControllerPartyManager getPartyManager() {
        return controller.getPartyManager();
    }

    @NotNull
    private ControllerFriendshipManager getFriendshipManager() {
        return controller.getFriendshipManager();
    }

    @NotNull
    private Optional<ControllerLaneInstance> getInstance(String id) {
        return controller.getInstance(id);
    }

    private void profilePacket(@NotNull RequestHelper helper, @NotNull ProfileRequest<?> request) {
        switch (request) {
            case ProfileRequest.GetProfileData packet ->
                    getDataManager().getProfileData(packet.uuid()).whenComplete((opt, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new ProfileResponse(opt.map(ControllerProfileData::convertRecord).orElse(null)));
                    });
            case ProfileRequest.CreateNew packet ->
                    getDataManager().createNewProfile(packet.profileType()).whenComplete((profile, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new ProfileResponse(profile.convertRecord()));
                    });
            case ProfileRequest.CreateSubProfile packet ->
                    getDataManager().getProfileData(packet.current()).thenApply(opt -> opt.orElse(null))
                            .thenCompose(current -> getDataManager().createSubProfile(current, packet.profileType(), packet.name(), packet.active()))
                            .whenComplete((profile, ex) -> {
                                if (ex != null) {
                                    helper.exception(ex);
                                    return;
                                }
                                helper.response(new ProfileResponse(profile.convertRecord()));
                            });
            case ProfileRequest.AddSubProfile packet -> getDataManager().getProfileData(packet.current())
                    .thenApply(opt -> opt.orElse(null))
                    .thenCompose(current ->
                            getDataManager().getProfileData(packet.subProfile())
                                    .thenApply(opt2 -> opt2.orElse(null))
                                    .thenCompose(subProfile -> getDataManager().addSubProfile(current, subProfile, packet.name(), packet.active())))
                    .whenComplete((status, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.status(status);
                    });
            case ProfileRequest.RemoveSubProfile packet -> getDataManager().getProfileData(packet.current())
                    .thenApply(opt -> opt.orElse(null))
                    .thenCompose(current ->
                            getDataManager().getProfileData(packet.subProfile())
                                    .thenApply(opt2 -> opt2.orElse(null))
                                    .thenCompose(subProfile -> getDataManager().removeSubProfile(current, subProfile, packet.name())))
                    .whenComplete((status, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.status(status);
                    });
            case ProfileRequest.ResetDelete packet -> getDataManager().getProfileData(packet.current())
                    .thenApply(opt -> opt.orElse(null))
                    .thenCompose(current -> getDataManager().resetDeleteProfile(current, packet.delete()))
                    .whenComplete((status, ex) -> helper.doneExceptionally(ex));
            case ProfileRequest.Copy packet -> getDataManager().getProfileData(packet.current())
                    .thenApply(opt -> opt.orElse(null))
                    .thenCompose(current ->
                            getDataManager().getProfileData(packet.from())
                                    .thenApply(opt2 -> opt2.orElse(null))
                                    .thenCompose(from -> getDataManager().copyProfile(current, from)))
                    .whenComplete((status, ex) -> helper.doneExceptionally(ex));
            case ProfileRequest.SetNetworkProfile packet -> {
                ControllerPlayer player = getPlayer(packet.player()).orElse(null);
                getDataManager().getProfileData(packet.profile())
                        .thenApply(opt -> opt.orElse(null))
                        .thenCompose(profile -> getDataManager().setNetworkProfile(player, profile))
                        .whenComplete((status, ex) -> helper.doneExceptionally(ex));
            }
            case ProfileRequest.GetNetworkProfile(UUID uuid) ->
                    getPlayerManager().getPlayerNetworkProfile(uuid).whenComplete((data, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new ProfileResponse(data.map(ProfileData::convertRecord).orElse(null)));
                    });
            default -> throw new IllegalStateException("Unexpected value: " + request);
        }
    }

    private void friendshipPacket(@NotNull RequestHelper helper, @NotNull FriendRequest<?> request) {
        switch (request) {
            case FriendRequest.GetInvitations(UUID uuid, boolean includeRequester, boolean includeInvited) ->
                    getPlayer(uuid).ifPresentOrElse(player ->
                                    helper.response(new FriendshipInvitations(getFriendshipManager().getInvitations(player, includeRequester, includeInvited).keySet().stream().toList())),
                            () -> helper.error(ResponseError.INVALID_PLAYER));
            case FriendRequest.ContainsInvitation(FriendshipInvitation invitation) ->
                    helper.string(getFriendshipManager().containsInvitation(invitation));
            case FriendRequest.InvalidateInvitation(FriendshipInvitation invitation) -> {
                getFriendshipManager().invalidateInvitation(invitation);
                helper.done();
            }
            case FriendRequest.Invite(FriendshipInvitation invitation, String username) -> {
                getFriendshipManager().invite(invitation, username);
                helper.done();
            }
            case FriendRequest.AcceptInvitation(FriendshipInvitation invitation) ->
                    getFriendshipManager().acceptInvitation(invitation).whenComplete((result, ex) -> helper.doneExceptionally(ex));
            case FriendRequest.GetFriendship(long friendshipId) ->
                    getFriendshipManager().getFriendship(friendshipId).whenComplete((result, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new Relationship(result));
                    });
            case FriendRequest.GetFriendships(UUID uuid) ->
                    getPlayer(uuid).ifPresentOrElse(player -> getFriendshipManager().getFriendships(player).whenComplete((result, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new Relationships(result));
                    }), () -> helper.error(ResponseError.INVALID_PLAYER));

            case FriendRequest.RemoveFriendship(long friendshipId) ->
                    getFriendshipManager().getFriendship(friendshipId).whenComplete((friendship, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }

                        if (friendship == null) {
                            helper.error(ResponseError.INVALID_ID);
                            throw new IllegalStateException("Friendship does not exist");
                        }

                        //TODO do not create new RelationshipRecord? fix that, however the retrieved friendshipRecord does not contain the ID.
                        getFriendshipManager().removeFriendship(new RelationshipRecord(friendshipId, friendship.players()))
                                .whenComplete((result, exception) -> helper.doneExceptionally(exception));
                    });
            default -> throw new IllegalStateException("Unexpected value: " + request);
        }
    }

    private void dataObjectPacket(@NotNull RequestHelper helper, @NotNull DataObjectRequest<?> request) {
        switch (request) {
            case DataObjectRequest.Read packet -> {
                if (!packet.permissionKey().isIndividual()) {
                    helper.error(ResponseError.ILLEGAL_ARGUMENT);
                    return;
                }
                dataManager.readDataObject(packet.permissionKey(), packet.id()).whenComplete((object, ex) -> {
                    if (ex != null) {
                        helper.exception(ex);
                    } else {
                        helper.response(new DataObjectResult(object.orElse(null)));
                    }
                });
            }
            case DataObjectRequest.Write packet -> {
                if (!packet.permissionKey().isIndividual()) {
                    helper.error(ResponseError.ILLEGAL_ARGUMENT);
                    return;
                }
                dataManager.writeDataObject(packet.permissionKey(), packet.object()).whenComplete((bool, ex) -> helper.doneExceptionally(ex));
            }
            case DataObjectRequest.Remove packet -> {
                if (!packet.permissionKey().isIndividual()) {
                    helper.error(ResponseError.ILLEGAL_ARGUMENT);
                    return;
                }
                dataManager.removeDataObject(packet.permissionKey(), packet.id()).whenComplete((bool, ex) -> helper.doneExceptionally(ex));
            }
            case DataObjectRequest.ListIds packet ->
                    dataManager.listDataObjectIds(packet.prefix()).whenComplete((object, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                        } else {
                            helper.response(new DataObjectIdsResult(object));
                        }
                    });
            case DataObjectRequest.ListAll packet ->
                    dataManager.listDataObjects(packet.prefix(), packet.permissionKey(), packet.version())
                            .whenComplete((object, ex) -> {
                                if (ex != null) {
                                    // TODO Add more exceptions. To write and remove as well!
                                    helper.exception(ex);
                                } else {
                                    helper.response(new DataObjectsResult(object));
                                }
                            });
            case DataObjectRequest.Copy packet -> {
                if (!packet.permissionKey().isIndividual()) {
                    helper.error(ResponseError.ILLEGAL_ARGUMENT);
                    return;
                }
                dataManager.copyDataObject(packet.permissionKey(), packet.sourceId(), packet.targetId()).whenComplete((bool, ex) -> helper.doneExceptionally(ex));
            }
            default -> throw new IllegalStateException("Unexpected value: " + request);
        }
    }

    private void partyPacket(@NotNull RequestHelper helper, @NotNull PartyRequest<?> request) {
        switch (request) {
            case PartyRequest.Get packet -> getPartyManager().getParty(packet.partyId()).ifPresentOrElse(
                    party -> helper.response(new PartyResponse(party.convertRecord())),
                    () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.GetPlayerParty packet -> getPlayer(packet.player()).ifPresentOrElse(
                    player -> player.getParty().ifPresentOrElse(
                            party -> helper.response(new PartyResponse(party.convertRecord())),
                            () -> {
                                if (!packet.createIfNeeded()) {
                                    helper.error(ResponseError.ILLEGAL_ARGUMENT);
                                    return;
                                }
                                getPartyManager().createParty(player).ifPresentOrElse(
                                        newParty -> helper.response(new PartyResponse(newParty.convertRecord())),
                                        () -> helper.error(ResponseError.ILLEGAL_ARGUMENT));
                            }),
                    () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.AcceptInvitation packet ->
                    getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                                    getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                                    helper.status(party.acceptInvitation(player)),
                                            () -> helper.error(ResponseError.INVALID_PLAYER)),
                            () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.AddInvitation packet ->
                    getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                                    getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                                    helper.status(party.addInvitation(player)),
                                            () -> helper.error(ResponseError.INVALID_PLAYER)),
                            () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.Create packet -> getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player -> {
                if (player.getParty().isPresent()) {
                    helper.error(ResponseError.ILLEGAL_STATE);
                    return;
                }
                getPartyManager().createParty(player).ifPresentOrElse(party ->
                                helper.response(new PartyResponse(party.convertRecord())),
                        () -> helper.error(ResponseError.ILLEGAL_STATE));
            }, () -> helper.error(ResponseError.INVALID_PLAYER));
            case PartyRequest.DenyInvitation packet ->
                    getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                                    getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                                    helper.status(party.denyInvitation(player)),
                                            () -> helper.error(ResponseError.INVALID_PLAYER)),
                            () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.Disband packet -> getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                            helper.status(party.disband()),
                    () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.JoinPlayer packet -> getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                            getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                            helper.status(party.joinPlayer(player)),
                                    () -> helper.error(ResponseError.INVALID_PLAYER)),
                    () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.RemovePlayer packet ->
                    getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                                    getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                                    helper.status(party.removePlayer(player)),
                                            () -> helper.error(ResponseError.INVALID_PLAYER)),
                            () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.SetInvitationsOnly packet ->
                    getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party -> {
                        party.setInvitationsOnly(packet.invitationsOnly());
                        helper.done();
                    }, () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.SetOwner packet -> getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                            getPlayerManager().getPlayer(packet.player()).ifPresentOrElse(player ->
                                            helper.status(party.setOwner(player)),
                                    () -> helper.error(ResponseError.INVALID_PLAYER)),
                    () -> helper.error(ResponseError.INVALID_ID));
            case PartyRequest.Warp packet -> getPartyManager().getParty(packet.partyId()).ifPresentOrElse(party ->
                            helper.status(party.warpParty()),
                    () -> helper.error(ResponseError.INVALID_ID));
            default -> throw new IllegalStateException("Unexpected value: " + request);
        }
    }

    private void handleGetRequests(@NotNull RequestHelper helper, @NotNull GetRequest<?> request) {
        switch (request) {
            case GetRequest.GetPlayer packet ->
                    helper.response(new Player(getPlayer(packet.uuid()).map(ControllerPlayer::convertRecord).orElse(null)));
            case GetRequest.GetPlayers ignored -> {
                ArrayList<PlayerRecord> data = new ArrayList<>();
                for (ControllerPlayer value : getPlayerManager().getPlayers()) {
                    // TODO Concurrent?
                    data.add(value.convertRecord());
                }
                helper.response(new Players(data));
            }
            case GetRequest.GetGame(long id) ->
                    helper.response(new GameResult(getGame(id).map(ControllerGame::convertRecord).orElse(null)));
            case GetRequest.GetGames ignored -> {
                ArrayList<GameRecord> data = new ArrayList<>();
                for (ControllerGame value : games.values()) {
                    // TODO Concurrent?
                    data.add(value.convertRecord());
                }
                helper.response(new GamesResult(data));
            }
            case GetRequest.GetInstance(String id) ->
                    helper.response(new InstanceResult(getInstance(id).map(ControllerLaneInstance::convertRecord).orElse(null)));
            case GetRequest.GetInstances ignored -> {
                ArrayList<InstanceRecord> data = new ArrayList<>();
                for (ControllerLaneInstance value : instances.values()) {
                    // TODO Concurrent?
                    data.add(value.convertRecord());
                }
                helper.response(new InstancesResult(data));
            }
            case GetRequest.GetSavedLocale(UUID networkProfile) ->
                    getDataManager().getProfileData(networkProfile).thenApply(opt -> opt.orElse(null))
                            .thenCompose(profile -> getPlayerManager().getSavedLocale(profile))
                            .whenComplete((locale, ex) -> {
                                if (ex != null) {
                                    helper.exception(ex);
                                    return;
                                }
                                helper.string(locale.map(Locale::toLanguageTag).orElse(null));
                            });
            case GetRequest.GetPlayerUsername(UUID uuid) ->
                    getPlayerManager().getPlayerUsername(uuid).whenComplete((username, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.string(username.orElse(null));
                    });
            case GetRequest.GetPlayerUuid(String name) ->
                    getPlayerManager().getPlayerUuid(name).whenComplete((uuid, ex) -> {
                        if (ex != null) {
                            helper.exception(ex);
                            return;
                        }
                        helper.response(new UUIDResult(uuid.orElse(null)));
                    });
            default -> throw new IllegalStateException("Unexpected value: " + request);
        }
    }

    @Override
    public void onConnect() {

    }

    @Override
    public void handleGenericPacket(@NotNull Packet genericPacket, @Nullable String from) {
        switch (genericPacket) {
            case SendMessagePacket(@NotNull UUID player, @NotNull Component message) ->
                    controller.sendMessage(player, message);
            case PartySubscribePacket packet -> getPartyManager().getParty(packet.partyId()).ifPresent(
                    party -> party.subscribeReplicated(from));
            case PartyUnsubscribePacket packet -> getPartyManager().getParty(packet.partyId()).ifPresent(
                    party -> party.unsubscribeReplicated(from));
            case InstanceStatusUpdatePacket(InstanceRecord rec) -> {
                if (from == null || !from.equals(rec.id())) {
                    // TODO Report?
                    return;
                }
                if (!instances.containsKey(rec.id())) {
                    instances.put(rec.id(), new ControllerLaneInstance(rec));
                    controller.handleControllerEvent(new InstanceRegisterEvent(instances.get(rec.id())));
                    return;
                }
                instances.get(rec.id()).applyRecord(rec);
            }
            default -> throw new IllegalStateException("Unexpected value: " + genericPacket);
        }
    }

    @Override
    public void handleRequest(@NotNull RequestHelper helper) {
        switch (helper.request()) {
            case ProfileRequest<?> pr -> profilePacket(helper, pr);
            case FriendRequest<?> fr -> friendshipPacket(helper, fr);
            case DataObjectRequest<?> dor -> dataObjectPacket(helper, dor);
            case PartyRequest<?> pr -> partyPacket(helper, pr);
            case GetRequest<?> gr -> handleGetRequests(helper, gr);
            case SetSavedLocale(UUID networkProfile, String locale) ->
                    getDataManager().getProfileData(networkProfile).thenApply(opt -> opt.orElse(null))
                            .thenCompose(profile -> getPlayerManager().setSavedLocale(profile, Locale.forLanguageTag(locale)).thenApply(data -> profile))
                            .whenComplete((profile, ex) -> {
                                if (ex != null) {
                                    helper.exception(ex);
                                    return;
                                }
                                controller.setEffectiveLocale(profile.getFirstSuperProfile(), Locale.forLanguageTag(locale)); // TODO On evnet
                                helper.done();
                            });
            case SetPlayerNickname(UUID uuid, String nickname) ->
                    getPlayer(uuid).ifPresentOrElse(player -> player.setNickname(nickname)
                            .whenComplete((result, ex) -> helper.doneExceptionally(ex)), () -> helper.error(ResponseError.INVALID_PLAYER));
            case QueueFinished packet -> getPlayer(packet.player()).ifPresentOrElse(player -> {
                // Player should have finished its queue, check whether it is allowed.
                player.getQueueRequest().ifPresentOrElse(queue -> {
                    // There is a queue, check if the state of the player was to transfer to the retrieved instance/game.
                    ControllerPlayerState state = player.getState();
                    if (state != null && state.getProperties() != null && state.getProperties().containsKey(LaneStateProperty.INSTANCE_ID)) {
                        // Check if we either joined the correct instance or game.
                        if (state.getName().equals(LanePlayerState.INSTANCE_TRANSFER) && state.getProperties().get(LaneStateProperty.INSTANCE_ID).getValue().equals(helper.from())) {
                            // We joined an instance.
                            ControllerPlayerState newState = new ControllerPlayerState(LanePlayerState.INSTANCE_ONLINE, Set.of(new ControllerStateProperty(LaneStateProperty.INSTANCE_ID, helper.from()), new ControllerStateProperty(LaneStateProperty.TIMESTAMP, System.currentTimeMillis())));
                            player.setState(newState);
                            player.setQueueRequest(null);
                            player.setGameId(null);
                            player.setInstanceId(helper.from());
                            helper.done();
                            Controller.getInstance().handleControllerEvent(new QueueFinishedEvent(player, queue, helper.from(), null));
                        } else if (packet.gameId() != null && state.getProperties().containsKey(LaneStateProperty.GAME_ID) && state.getProperties().get(LaneStateProperty.GAME_ID).getValue().equals(packet.gameId()) && state.getName().equals(LanePlayerState.GAME_TRANSFER)) {
                            // We joined a game.
                            ControllerPlayerState newState = new ControllerPlayerState(LanePlayerState.GAME_ONLINE, Set.of(new ControllerStateProperty(LaneStateProperty.INSTANCE_ID, helper.from()), new ControllerStateProperty(LaneStateProperty.GAME_ID, packet.gameId()), new ControllerStateProperty(LaneStateProperty.TIMESTAMP, System.currentTimeMillis())));
                            player.setState(newState);
                            player.setQueueRequest(null);
                            player.setGameId(packet.gameId());
                            player.setInstanceId(helper.from());
                            helper.done();
                            Controller.getInstance().handleControllerEvent(new QueueFinishedEvent(player, queue, helper.from(), packet.gameId()));
                        } else {
                            // We cannot accept this queue finalization.
                            helper.error(ResponseError.ILLEGAL_STATE);
                        }
                        return;
                    }
                    helper.error(ResponseError.ILLEGAL_STATE);
                }, () -> helper.error(ResponseError.ILLEGAL_STATE));
            }, () -> helper.error(ResponseError.INVALID_PLAYER));
            case GameStatusUpdate(GameRecord record) -> {
                long gameId = record.gameId();
                if (!record.instanceId().equals(helper.from())) {
                    helper.error(ResponseError.INSUFFICIENT_RIGHTS);
                    return;
                }
                if (!games.containsKey(gameId)) {
                    // A new game has been created, yeey!
                    games.put(gameId, new ControllerGame(record));
                    helper.done();
                    return;
                }
                ControllerGame game = games.get(gameId);
                if (!game.getInstanceId().equals(helper.from())) {
                    helper.error(ResponseError.INSUFFICIENT_RIGHTS);
                    return;
                }
                games.get(gameId).applyRecord(record);
                helper.done();
            }
            case GameShutdown(long gameId) -> {
                ControllerGame game = games.get(gameId);
                if (game == null) {
                    helper.error(ResponseError.INVALID_ID);
                    return;
                }
                if (!game.getInstanceId().equals(helper.from())) {
                    helper.error(ResponseError.INSUFFICIENT_RIGHTS);
                    return;
                }
                // Remove the game
                games.remove(gameId);
                // Update queue
                game.getOnline().forEach(uuid -> getPlayer(uuid).ifPresent(player -> {
                    player.setGameId(null);
                    if (player.getQueueRequest().isEmpty()) {
                        // We do not have a queue yet, requeue for a new server
                        // We NEED one, so do not allow none
                        player.queue(new QueueRequest(QueueRequestReason.GAME_SHUTDOWN, null, QueueRequestParameters.lobbyParameters), false);
                    }
                }));
                helper.done();
            }
            case GameQuit(UUID uuid) -> getPlayerManager().getPlayer(uuid).ifPresentOrElse(player -> {
                player.getGameId().flatMap(this::getGame).ifPresentOrElse(game -> {
                    if (!game.getInstanceId().equals(helper.from())) {
                        helper.error(ResponseError.INSUFFICIENT_RIGHTS);
                        return;
                    }
                    // Okay we can quit the game
                    player.setGameId(null);
                    if (player.getQueueRequest().isEmpty()) {
                        // We do not have a queue yet, requeue for a new server
                        // We NEED one, so do not allow none
                        player.queue(new QueueRequest(QueueRequestReason.GAME_QUIT, null, QueueRequestParameters.lobbyParameters), false);
                    }
                    helper.done();
                }, () -> helper.error(ResponseError.INVALID_ID));
            }, () -> helper.error(ResponseError.INVALID_ID));
            case Queue(UUID uuid, QueueRequestParameters parameters) -> {
                getPlayer(uuid).ifPresentOrElse(player -> player.queue(new QueueRequest(QueueRequestReason.PLUGIN_INSTANCE, parameters), true)
                        .whenComplete((result, exception) -> helper.doneExceptionally(exception)), () -> helper.error(ResponseError.INVALID_PLAYER));
            }
            case GameId ignored -> {
                long newId;
                do {
                    newId = System.currentTimeMillis();
                } while (games.containsKey(newId));
                // TODO Do reservation, we do not want doubles!
                helper.response(new LongResult(newId));
            }
            default -> throw new IllegalStateException("Unexpected value: " + helper.request());
        }
    }

    @NotNull
    public Connection getConnection() {
        return controller.getConnection();
    }
}

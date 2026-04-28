package com.lahuca.laneinstance;

import com.github.benmanes.caffeine.cache.Cache;
import com.lahuca.lane.LanePlayer;
import com.lahuca.lane.ReconnectConnection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.packet.InstanceUpdatePlayerPacket;
import com.lahuca.lane.connection.packet.QueueCancelledPacket;
import com.lahuca.lane.connection.packet.party.*;
import com.lahuca.lane.connection.request.RequestHelper;
import com.lahuca.lane.connection.request.ResponseError;
import com.lahuca.lane.connection.request.payloads.request.GameShutdown;
import com.lahuca.lane.connection.request.payloads.request.InstanceJoin;
import com.lahuca.lane.events.LaneEvent;
import com.lahuca.lane.queue.QueueRequest;
import com.lahuca.lane.records.PartyRecord;
import com.lahuca.lane.records.PlayerRecord;
import com.lahuca.laneinstance.events.QueueCancelledEvent;
import com.lahuca.laneinstance.events.party.*;
import com.lahuca.laneinstance.game.InstanceGame;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class InstanceInputPacket implements PacketListener {

    private final @NotNull LaneInstance instance;
    private final Cache<Long, InstanceParty> partyReplicas;

    public InstanceInputPacket(@NotNull LaneInstance instance, Cache<Long, InstanceParty> partyReplicas) {
        this.instance = instance;
        this.partyReplicas = partyReplicas;
    }

    public InstancePlayerManager getPlayerManager() {
        return instance.getPlayerManager();
    }

    public Optional<InstanceGame> getInstanceGame(long gameId) {
        return instance.getInstanceGame(gameId);
    }

    public <E extends LaneEvent> CompletableFuture<E> handleInstanceEvent(E event) {
        return instance.handleInstanceEvent(event);
    }

    public void disconnectPlayer(UUID player, Component reason) {
        instance.disconnectPlayer(player, reason);
    }

    @Override
    public void onConnect() {
        instance.onConnect();
    }

    @Override
    public void handleGenericPacket(@NotNull Packet inPacket, @Nullable String from) {
        switch (inPacket) {
            case InstanceUpdatePlayerPacket(PlayerRecord playerRecord) ->
                    getPlayerManager().getInstancePlayer(playerRecord.uuid()).ifPresent(player -> player.applyRecord(playerRecord));
            case QueueCancelledPacket(UUID player, QueueRequest queue, boolean disconnected) ->
                    getPlayerManager().getInstancePlayer(player).ifPresent(current ->
                            handleInstanceEvent(new QueueCancelledEvent(current, queue, disconnected)));
            case PartyEventPacket packet -> {
                InstanceParty party = partyReplicas.getIfPresent(packet.partyId());
                if (party != null) {
                    switch (packet) {
                        case S2CPartyAcceptInvitationPacket(
                                long partyId, UUID player, PartyRecord value
                        ) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartyAcceptInvitationEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyAddInvitationPacket(
                                long partyId, UUID invited, PartyRecord value
                        ) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(invited).ifPresent(current -> {
                                handleInstanceEvent(new PartyAddInvitationEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyCreatePacket(long partyId, UUID player, PartyRecord value) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartyCreateEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyDenyInvitationPacket(
                                long partyId, UUID player, PartyRecord value
                        ) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartyDenyInvitationEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyDisbandPacket(long partyId) -> {
                            party.removeReplicated();
                            partyReplicas.invalidate(partyId);
                            handleInstanceEvent(new PartyDisbandEvent(party));
                        }
                        case S2CPartyJoinPlayerPacket(long partyId, UUID player, PartyRecord value) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartyJoinPlayerEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyRemovePlayerPacket(
                                long partyId, UUID player, PartyRecord value
                        ) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartyRemovePlayerEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartySetInvitationsOnlyPacket(
                                long partyId, boolean invitationsOnly, PartyRecord value
                        ) -> {
                            party.applyRecord(value);
                            handleInstanceEvent(new PartySetInvitationsOnlyEvent(party, invitationsOnly));

                        }
                        case S2CPartySetOwnerPacket(long partyId, UUID player, PartyRecord value) -> {
                            party.applyRecord(value);
                            getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                                handleInstanceEvent(new PartySetOwnerEvent(party, current)); // TODO Only when player is online?
                            });
                        }
                        case S2CPartyWarpPacket(long partyId) -> {
                            handleInstanceEvent(new PartyWarpEvent(party));
                        }

                        default -> throw new IllegalStateException("Unexpected value: " + packet);
                    }
                } else {
                    if (packet instanceof S2CPartyCreatePacket(
                            long partyId, UUID player, PartyRecord value
                    )) {
                        InstanceParty newParty = new InstanceParty(value);
                        partyReplicas.put(partyId, newParty);
                        getPlayerManager().getInstancePlayer(player).ifPresent(current -> {
                            handleInstanceEvent(new PartyCreateEvent(newParty, current)); // TODO Only when player is online?
                        });
                    }
                }
            }
            default -> throw new IllegalStateException("Unexpected value: " + inPacket);
        }
    }

    @Override
    public void handleRequest(@NotNull RequestHelper helper) {
        switch (helper.request()) {
            case InstanceJoin packet -> {
                // TODO This all assumes we do all party members one at a time!!
                // Check if we can even join that queue type
                HashSet<LanePlayer> kickable = null;
                Map<UUID, Integer> playerMap = Map.of(packet.player().uuid(), packet.player().queuePriority());
                Set<UUID> playerSet = Set.of(packet.player().uuid());
                if (!getPlayerManager().hasQueueSlots(playerSet, packet.queueType())) {
                    // Cannot grant slot yet, check if we even can join
                    if (!getPlayerManager().isQueueJoinable(packet.queueType())) {
                        // We cannot join the queue type
                        helper.error(ResponseError.NO_FREE_SLOTS);
                        return;
                    }
                    // Okay, check if we can kick someone
                    kickable = getPlayerManager().findKickableLanePlayers(playerMap, packet.queueType(), packet.gameId(), getPlayerManager()::getInstancePlayer);
                    if (kickable == null) {
                        // We could not find a slot
                        helper.error(ResponseError.NO_FREE_SLOTS);
                        return;
                    }
                    // Okay so we can kick the given player to join the instance (and game if present). First wait for game checks.
                }
                if (packet.gameId() != null) {
                    // Do the same for the game
                    Optional<InstanceGame> instanceGame = getInstanceGame(packet.gameId());
                    if (instanceGame.isEmpty()) {
                        helper.error(ResponseError.INVALID_ID);
                        return;
                    }
                    InstanceGame game = instanceGame.get();
                    // Check if we can even join that queue type
                    if (!game.hasQueueSlots(playerSet, packet.queueType())) {
                        // Cannot grant slot yet, check if we even can join
                        if (!game.isQueueJoinable(packet.queueType())) {
                            // We cannot join the queue type
                            helper.error(ResponseError.NO_FREE_SLOTS);
                            return;
                        }
                        // Okay, so we need to kick someone
                        if (kickable == null) {
                            // So we kick someone
                            kickable = getPlayerManager().findKickableLanePlayers(playerMap, packet.queueType(), packet.gameId(), getPlayerManager()::getInstancePlayer);
                            if (kickable == null) {
                                // We could not find a slot
                                helper.error(ResponseError.NO_FREE_SLOTS);
                                return;
                            }
                        }
                        // So if there was already someone found, they will be kicked
                    }
                }
                if (kickable != null) {
                    // Kick the player, we can proceed basically
                    kickable.forEach(kick -> {
                        disconnectPlayer(kick.getUuid(), Component.translatable("queue.kick.lowPriority")); // TODO Translate!!
                    });
                }
                // We are here, so we can apply it.
                getPlayerManager().registerPlayer(packet.player(), new InstancePlayer.RegisterData(packet.queueType(), packet.parameter(), packet.gameId()));
                helper.done();
            }
            case GameShutdown(long gameId) ->
                    instance.unregisterGame(gameId).whenComplete((data, ex) -> helper.doneExceptionally(ex));
            default -> throw new IllegalStateException("Unexpected value: " + helper.request());
        }
    }

    @NotNull
    public ReconnectConnection getConnection() {
        return instance.getConnection();
    }
}

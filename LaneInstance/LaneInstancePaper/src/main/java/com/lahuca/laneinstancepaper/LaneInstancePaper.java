/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 19-3-2024 at 11:22 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.laneinstancepaper;

import com.lahuca.lane.ReconnectConnection;
import com.lahuca.lane.connection.netty.client.LaneClient;
import com.lahuca.lane.data.ordered.OrderedData;
import com.lahuca.lane.data.ordered.OrderedDataComponents;
import com.lahuca.lane.events.LaneEvent;
import com.lahuca.laneinstance.InstanceInstantiationException;
import com.lahuca.laneinstance.LaneInstance;
import com.lahuca.laneinstance.events.*;
import com.lahuca.laneinstance.events.party.*;
import com.lahuca.laneinstance.game.InstanceGame;
import com.lahuca.laneinstancepaper.events.*;
import com.lahuca.laneinstancepaper.events.party.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLocaleChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Base point for Lane Instances running on Paper.
 * This provides the base LaneInstance code with the required code that is platform specific.
 * To retrieve a Lane Instance object use {@link #get()} or {@link #implementation()}.
 */
public class LaneInstancePaper extends JavaPlugin implements Listener {

    private LaneInstancePaper instance;

    public static Optional<LaneInstance> impl() {
        return implementation();
    }

    public static Optional<LaneInstance> implementation() {
        return Optional.ofNullable(LaneInstance.getInstance());
    }

    public static Optional<LaneInstance> get() {
        return implementation();
    }

    @Override
    public void onDisable() {
        implementation().ifPresent(LaneInstance::shutdown);
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);

        FileConfiguration configuration = getConfig();

        String id = configuration.getString("id");
        int gameAddressPort = configuration.getInt("gameAddressPort", -1);
        if (gameAddressPort < 0) gameAddressPort = getServer().getPort();
        String gameAddress = configuration.getString("gameAddress");
        // TODO Maybe onReconnect?
        ReconnectConnection connection = null;
        if (configuration.getString("connection.type", "SOCKET").equalsIgnoreCase("SOCKET")) {
            connection = new LaneClient(
                    Objects.requireNonNull(id),
                    Objects.requireNonNull(configuration.getString("connection.ip")),
                    configuration.getInt("connection.port"),
                    configuration.getBoolean("connection.socket.ssl"),
                    configuration.getString("connection.clientSecret")) {
                @Override
                public void onClose(boolean finalClose) {
                    getServer().getOnlinePlayers().forEach(player -> {
                        if (getServer().isPrimaryThread()) {
                            player.kick(Component.text("Connection closed between Instance and Controller"));
                        } else if (isEnabled()) {
                            getServer().getScheduler().runTask(LaneInstancePaper.this, () -> player.kick(Component.text("Connection closed between Instance and Controller")));
                        }
                    });
                    if (finalClose) {
                        implementation().ifPresent(is -> {
                            Collection<InstanceGame> games = new ArrayList<>(is.getInstanceGames());
                            games.forEach(game -> is.unregisterGame(game.getGameId()));
                        });
                        // More work
                    }
                }
            };
        }

        String type = configuration.getString("type");
        boolean onlineJoinable = configuration.getBoolean("onlineJoinable");
        boolean playersJoinable = configuration.getBoolean("playersJoinable");
        boolean playingJoinable = configuration.getBoolean("playingJoinable");
        int maxOnlineSlots = configuration.getInt("maxOnlineSlots");
        int maxPlayersSlots = configuration.getInt("maxPlayersSlots");
        int maxPlayingSlots = configuration.getInt("maxPlayingSlots");
        boolean onlineKickable = configuration.getBoolean("onlineKickable");
        boolean playersKickable = configuration.getBoolean("playersKickable");
        boolean playingKickable = configuration.getBoolean("playingKickable");
        boolean isPrivate = configuration.getBoolean("isPrivate");
        try {
            new Implementation(id, gameAddress, gameAddressPort, connection, type, onlineJoinable, playersJoinable, playingJoinable, maxOnlineSlots, maxPlayersSlots, maxPlayingSlots, onlineKickable, playersKickable, playingKickable, isPrivate);
        } catch (IOException e) {
            e.printStackTrace(); // TODO Send message with exception
            getServer().getPluginManager().disablePlugin(this);
        } catch (InstanceInstantiationException e) {
            LaneInstance.getInstance().getPlayerManager().updateJoinableSlots(onlineJoinable, playersJoinable,
                    playingJoinable, maxOnlineSlots, maxPlayersSlots, maxPlayingSlots,
                    onlineKickable, playersKickable, playingKickable, isPrivate);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.joinMessage(null);
        implementation().ifPresent(impl -> impl.getPlayerManager().joinInstance(event.getPlayer().getUniqueId()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.quitMessage(null);
        implementation().ifPresent(impl -> impl.getPlayerManager().quitInstance(event.getPlayer().getUniqueId()));
    }

    @EventHandler
    public void onLocaleChange(PlayerLocaleChangeEvent event) {
        // TODO! Paper has no solutions yet
    }

    private class Implementation extends LaneInstance {

        private Implementation(String id, String gameAddress, int gameAddressPort, ReconnectConnection connection, String type, boolean onlineJoinable, boolean playersJoinable, boolean playingJoinable, int maxOnlineSlots, int maxPlayersSlots, int maxPlayingSlots, boolean onlineKickable, boolean playersKickable, boolean playingKickable, boolean isPrivate) throws IOException, InstanceInstantiationException {
            super(id, gameAddress, gameAddressPort, connection, type, onlineJoinable, playersJoinable, playingJoinable, maxOnlineSlots, maxPlayersSlots, maxPlayingSlots, onlineKickable, playersKickable, playingKickable, isPrivate);
        }

        private Server getServer() {
            return LaneInstancePaper.this.getServer();
        }

        @Override
        public void disconnectPlayer(UUID player, Component message) {
            Player p = getServer().getPlayer(player);
            if (p != null && p.isOnline()) {
                if (getServer().isPrimaryThread()) {
                    p.kick(message);
                } else if (isEnabled()) {
                    getServer().getScheduler().runTask(LaneInstancePaper.this, () -> p.kick(message));
                }
            }
        }

        @Override
        public <E extends LaneEvent> CompletableFuture<E> handleInstanceEvent(E event) {
            // Construct the paper event
            PaperInstanceEvent<?> paperEvent = switch (event) {
                case InstanceJoinEvent obj -> new PaperInstanceJoinEvent(obj);
                case InstanceJoinGameEvent obj -> new PaperInstanceJoinGameEvent(obj);
                case InstanceQuitEvent obj -> new PaperInstanceQuitEvent(obj);
                case InstanceQuitGameEvent obj -> new PaperInstanceQuitGameEvent(obj);
                case InstanceSwitchGameQueueTypeEvent obj -> new PaperInstanceSwitchGameQueueTypeEvent(obj);
                case InstanceSwitchQueueTypeEvent obj -> new PaperInstanceSwitchQueueTypeEvent(obj);
                case InstanceStartupGameEvent obj -> new PaperInstanceStartupGameEvent(obj);
                case InstanceShutdownGameEvent obj -> new PaperInstanceShutdownGameEvent(obj);
                case QueueCancelledEvent obj -> new PaperQueueCancelledEvent(obj);
                case PartyAcceptInvitationEvent obj -> new PaperPartyAcceptInvitationEvent(obj);
                case PartyAddInvitationEvent obj -> new PaperPartyAddInvitationEvent(obj);
                case PartyCreateEvent obj -> new PaperPartyCreateEvent(obj);
                case PartyDenyInvitationEvent obj -> new PaperPartyDenyInvitationEvent(obj);
                case PartyDisbandEvent obj -> new PaperPartyDisbandEvent(obj);
                case PartyJoinPlayerEvent obj -> new PaperPartyJoinPlayerEvent(obj);
                case PartyRemovePlayerEvent obj -> new PaperPartyRemovePlayerEvent(obj);
                case PartySetInvitationsOnlyEvent obj -> new PaperPartySetInvitationsOnlyEvent(obj);
                case PartySetOwnerEvent obj -> new PaperPartySetOwnerEvent(obj);
                case PartyWarpEvent obj -> new PaperPartyWarpEvent(obj);
                case NickPreSetEvent obj -> new PaperNickPreSetEvent(obj);
                case NickSetEvent obj -> new PaperNickSetEvent(obj);
                default -> new PaperInstanceGenericEvent(event);
            };
            // Call the event, this will also update our parameter here
            paperEvent.callEvent();
            return CompletableFuture.completedFuture(event);
        }

        @Override
        public void runOnMainThread(Runnable runnable) {
            getServer().getScheduler().runTask(instance, runnable);
        }

        @Override
        public void updatePlayerListName(UUID uuid) {
            Player player = getServer().getPlayer(uuid);
            if (player == null) return;
            getPlayerManager().getInstancePlayer(uuid).ifPresent(instancePlayer -> {
                OrderedDataComponents dataComponents = instancePlayer.getPlayerListNameData();

                Component component = dataComponents.asComponent();
                player.playerListName(component);

                List<OrderedData<Integer>> sortedPriorities = instancePlayer.getSortPriorityData().sort();
                if (!sortedPriorities.isEmpty()) player.setPlayerListOrder(sortedPriorities.getFirst().getData());

                for (Player online : Bukkit.getOnlinePlayers()) {
                    updateScoreboardTeam(player, online);
                    updateScoreboardTeam(online, player);
                }
            });
        }

        private void updateScoreboardTeam(@NotNull Player player, Player target) {
            getPlayerManager().getInstancePlayer(player.getUniqueId()).ifPresent(instancePlayer -> {
                OrderedDataComponents dataComponents = instancePlayer.getPlayerListNameData();
                Scoreboard scoreboard = target.getScoreboard();
                String teamName = "playerListName_" + player.getName();

                Team scoreboardTeam = scoreboard.getTeam(teamName);
                if (scoreboardTeam != null) scoreboardTeam.unregister();
                scoreboardTeam = scoreboard.registerNewTeam(teamName);

                Component suffix = dataComponents.getGroupComponent(data -> data.getPriority() < 0);
                scoreboardTeam.prefix(dataComponents.getGroupComponent(data -> data.getPriority() > 0));
                scoreboardTeam.suffix(suffix.equals(Component.empty()) ? suffix : Component.empty().appendSpace().append(suffix));

                TextColor nameColor = findFirstColor(dataComponents.getGroupComponent(data -> data.getPriority() == 0));
                if (nameColor != null) scoreboardTeam.color(NamedTextColor.nearestTo(nameColor));

                scoreboardTeam.addPlayer(player);
            });
        }

        private TextColor findFirstColor(Component component) {//TODO probably move somewhere else? as Utils?
            if (component == null) return null;

            TextColor color = component.style().color();
            if (color != null) return color;

            for (Component child : component.children()) {
                TextColor childColor = findFirstColor(child);
                if (childColor != null) return childColor;
            }
            return null;
        }
    }
}
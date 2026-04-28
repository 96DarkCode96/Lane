package com.lahuca.lane.connection.request.payloads.request;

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
 * @date 26.04.2026
 **/
public interface GetRequest<T extends Payload.Response<?>> extends Payload.Request<T> {
    record GetGame(long id) implements GetRequest<GameResult> {

        public static final @NotNull Codec<ByteBuf, GetGame> CODEC = Codec.composite(
                Codecs.LONG, GetGame::id,
                GetGame::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_GAME;
        }

    }

    final class GetGames implements GetRequest<GamesResult> {

        public static final @NotNull GetRequest.GetGames INSTANCE = new GetGames();
        public static final @NotNull Codec<ByteBuf, GetGames> CODEC = Codecs.unit(INSTANCE);

        private GetGames() {
        }

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_GAMES;
        }

    }

    record GetInstance(@NotNull String id) implements GetRequest<InstanceResult> {

        public static final @NotNull Codec<ByteBuf, GetInstance> CODEC = Codec.composite(
                Codecs.STRING, GetInstance::id,
                GetInstance::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_INSTANCE;
        }

    }

    final class GetInstances implements GetRequest<InstancesResult> {

        public static final @NotNull GetRequest.GetInstances INSTANCE = new GetInstances();
        public static final @NotNull Codec<ByteBuf, GetInstances> CODEC = Codecs.unit(INSTANCE);

        private GetInstances() {
        }

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_INSTANCES;
        }

    }

    record GetPlayer(@NotNull UUID uuid) implements GetRequest<Player> {

        public static final @NotNull Codec<ByteBuf, GetPlayer> CODEC = Codec.composite(
                Codecs.UUID, GetPlayer::uuid,
                GetPlayer::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PLAYER;
        }

    }

    final class GetPlayers implements GetRequest<Players> {

        public static final @NotNull GetRequest.GetPlayers INSTANCE = new GetPlayers();
        public static final @NotNull Codec<ByteBuf, GetPlayers> CODEC = Codecs.unit(INSTANCE);

        private GetPlayers() {
        }

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PLAYERS;
        }

    }

    record GetPlayerUsername(@NotNull UUID uuid) implements GetRequest<StringResult> {

        public static final @NotNull Codec<ByteBuf, GetPlayerUsername> CODEC = Codec.composite(
                Codecs.UUID, GetPlayerUsername::uuid,
                GetPlayerUsername::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PLAYER_USERNAME;
        }

    }

    record GetPlayerUuid(@NotNull String name) implements GetRequest<UUIDResult> {

        public static final @NotNull Codec<ByteBuf, GetPlayerUuid> CODEC = Codec.composite(
                Codecs.PLAYER_NAME, GetPlayerUuid::name,
                GetPlayerUuid::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PLAYER_UUID;
        }

    }

    record GetSavedLocale(@NotNull UUID networkProfile) implements GetRequest<StringResult> {

        public static final @NotNull Codec<ByteBuf, GetSavedLocale> CODEC = Codec.composite(
                Codecs.UUID, GetSavedLocale::networkProfile,
                GetSavedLocale::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_SAVED_LOCALE;
        }

    }
}

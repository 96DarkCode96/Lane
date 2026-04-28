/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 19-3-2024 at 13:27 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public record GameRecord(long gameId, @NotNull String instanceId, @Nullable String gameType, @Nullable String gameMode,
                         @Nullable String gameMap, @NotNull Set<UUID> reserved, @NotNull QueueTypeRecord online,
                         @NotNull QueueTypeRecord players, @NotNull QueueTypeRecord playing, boolean isPrivate,
                         @Nullable String state, @NotNull Map<String, StatePropertyRecord> properties) {

    public static final @NotNull Codec<ByteBuf, GameRecord> CODEC = new Codec<>() {
        private final Codec<ByteBuf, Map<String, StatePropertyRecord>> propertyCodec = Codecs.map(Codecs.STRING, StatePropertyRecord.CODEC);
        private final Codec<ByteBuf, Set<UUID>> setUuidCodec = Codecs.set(Codecs.UUID);

        @Override
        public GameRecord decode(ByteBuf stream) {
            long gameId = Codecs.LONG.decode(stream);
            String instanceId = Codecs.STRING.decode(stream);
            String gameType = Codecs.NULL_STRING.decode(stream);
            String gameMode = Codecs.NULL_STRING.decode(stream);
            String gameMap = Codecs.NULL_STRING.decode(stream);
            Set<UUID> reserved = setUuidCodec.decode(stream);
            QueueTypeRecord online = QueueTypeRecord.CODEC.decode(stream);
            QueueTypeRecord players = QueueTypeRecord.CODEC.decode(stream);
            QueueTypeRecord playing = QueueTypeRecord.CODEC.decode(stream);
            boolean isPrivate = Codecs.BOOL.decode(stream);
            String state = Codecs.NULL_STRING.decode(stream);
            Map<String, StatePropertyRecord> properties = propertyCodec.decode(stream);

            return new GameRecord(gameId, instanceId, gameType, gameMode, gameMap, reserved, online, players, playing, isPrivate, state, properties);
        }

        @Override
        public void encode(ByteBuf stream, GameRecord value) {
            Codecs.LONG.encode(stream, value.gameId);
            Codecs.STRING.encode(stream, value.instanceId);
            Codecs.NULL_STRING.encode(stream, value.gameType);
            Codecs.NULL_STRING.encode(stream, value.gameMode);
            Codecs.NULL_STRING.encode(stream, value.gameMap);
            setUuidCodec.encode(stream, value.reserved);
            QueueTypeRecord.CODEC.encode(stream, value.online);
            QueueTypeRecord.CODEC.encode(stream, value.players);
            QueueTypeRecord.CODEC.encode(stream, value.playing);
            Codecs.BOOL.encode(stream, value.isPrivate);
            Codecs.NULL_STRING.encode(stream, value.state);
            propertyCodec.encode(stream, value.properties);
        }
    };

}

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
import com.lahuca.lane.queue.QueueRequest;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record PlayerRecord(@NotNull UUID uuid, @NotNull String username, @NotNull UUID networkProfileUuid,
                           @Nullable String nickname, @Nullable QueueRequest queueRequest,
                           @Nullable String instanceId, @Nullable Long gameId, @NotNull PlayerStateRecord state,
                           @Nullable Long partyId, int queuePriority) {

    public static final @NotNull Codec<ByteBuf, PlayerRecord> CODEC = Codec.composite(
            Codecs.UUID, PlayerRecord::uuid,
            Codecs.PLAYER_NAME, PlayerRecord::username,
            Codecs.UUID, PlayerRecord::networkProfileUuid,
            Codecs.nullable(Codecs.PLAYER_NAME), PlayerRecord::nickname,
            Codecs.nullable(QueueRequest.CODEC), PlayerRecord::queueRequest,
            Codecs.NULL_STRING, PlayerRecord::instanceId,
            Codecs.NULL_LONG, PlayerRecord::gameId,
            PlayerStateRecord.CODEC, PlayerRecord::state,
            Codecs.NULL_LONG, PlayerRecord::partyId,
            Codecs.VAR_INT, PlayerRecord::queuePriority,
            PlayerRecord::new
    );

}

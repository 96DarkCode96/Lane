/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 30-7-2024 at 20:23 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.lane.queue;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Contains the data for a stage that has been done.
 * The result represents what has happened for the stage to fail/succeed.
 * The other parameters represent what has tried to join.
 *
 * @param result        The result.
 * @param resultMessage an additional message that caused the result
 * @param queueType     the queue type that was failed/succeeded
 * @param instanceId    The ID of an instance to join, also the ID of the instance of the game.
 * @param gameId        The ID of a game to join.
 */
public record QueueStage(@NotNull QueueStageResult result, @Nullable Component resultMessage,
                         @NotNull QueueType queueType,
                         @Nullable String instanceId, @Nullable Long gameId) {

    public static final @NotNull Codec<ByteBuf, QueueStage> CODEC = Codec.composite(
            Codecs.enumeration(QueueStageResult.class), QueueStage::result,
            Codecs.nullable(Codecs.COMPONENT), QueueStage::resultMessage,
            Codecs.enumeration(QueueType.class), QueueStage::queueType,
            Codecs.NULL_STRING, QueueStage::instanceId,
            Codecs.NULL_LONG, QueueStage::gameId,
            QueueStage::new
    );

    public QueueStage(@NotNull QueueStageResult result, @NotNull QueueType queueType, @Nullable String instanceId, @Nullable Long gameId) {
        this(result, null, queueType, instanceId, gameId);
    }

    @NotNull
    public Optional<Component> getResultMessage() {
        return Optional.ofNullable(resultMessage);
    }

}

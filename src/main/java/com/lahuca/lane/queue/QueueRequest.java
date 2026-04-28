/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 30-7-2024 at 20:14 UTC+1.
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record QueueRequest(@NotNull QueueRequestReason reason,
                           @Nullable Component reasonMessage,
                           @NotNull QueueRequestParameters parameters,
                           @NotNull List<QueueStage> stages) {

    public static final @NotNull Codec<ByteBuf, QueueRequest> CODEC = Codec.composite(
            Codecs.enumeration(QueueRequestReason.class), QueueRequest::reason,
            Codecs.nullable(Codecs.COMPONENT), QueueRequest::reasonMessage,
            QueueRequestParameters.CODEC, QueueRequest::parameters,
            Codecs.list(QueueStage.CODEC), QueueRequest::stages,
            QueueRequest::new
    );

    public QueueRequest(@NotNull QueueRequestReason reason, @NotNull QueueRequestParameters parameters) {
        this(reason, null, parameters);
    }

    public QueueRequest(@NotNull QueueRequestReason reason, @Nullable Component reasonMessage, @NotNull QueueRequestParameters parameters) {
        this(reason, reasonMessage, parameters, new ArrayList<>());
    }

    @NotNull
    public Optional<Component> getReasonMessage() {
        return Optional.ofNullable(reasonMessage);
    }

    @NotNull
    public Optional<QueueStage> getFirstStage() {
        return stages.isEmpty() ? Optional.empty() : Optional.of(stages.getLast());
    }

    @NotNull
    public Optional<QueueStage> getLastStage() {
        return stages.isEmpty() ? Optional.empty() : Optional.of(stages.getFirst());
    }

}

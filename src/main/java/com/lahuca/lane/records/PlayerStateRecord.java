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

import java.util.Map;

public record PlayerStateRecord(@NotNull String name, @NotNull Map<String, StatePropertyRecord> properties) {
    public static final @NotNull Codec<ByteBuf, PlayerStateRecord> CODEC = Codec.composite(
            Codecs.STRING, PlayerStateRecord::name,
            Codecs.map(Codecs.STRING, StatePropertyRecord.CODEC), PlayerStateRecord::properties,
            PlayerStateRecord::new
    );
}

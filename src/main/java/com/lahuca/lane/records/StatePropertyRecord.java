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

public record StatePropertyRecord(@NotNull String id, Object value, Object extraData) {

    public static final @NotNull Codec<ByteBuf, StatePropertyRecord> CODEC = Codec.composite(
            Codecs.STRING, StatePropertyRecord::id,
            Codecs.jsonCodec(Object.class), StatePropertyRecord::value,
            Codecs.jsonCodec(Object.class), StatePropertyRecord::extraData,
            StatePropertyRecord::new
    );
    // TODO: Definitely change this later
}

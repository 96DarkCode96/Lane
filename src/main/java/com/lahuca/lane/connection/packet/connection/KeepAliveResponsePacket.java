/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 24-2-2025 at 23:36 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2025
 */
package com.lahuca.lane.connection.packet.connection;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

public record KeepAliveResponsePacket(int challenge, long time) implements Packet {

    public static final @NotNull Codec<ByteBuf, KeepAliveResponsePacket> PACKET_CODEC = Codec.composite(
            Codecs.INT, KeepAliveResponsePacket::challenge,
            Codecs.LONG, KeepAliveResponsePacket::time,
            KeepAliveResponsePacket::new
    );

    public KeepAliveResponsePacket(int challenge) {
        this(challenge, System.currentTimeMillis());
    }

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.KEEP_ALIVE_RESPONSE;
    }
}

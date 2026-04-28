package com.lahuca.lane.connection;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.IdPacketCodec;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public record PacketType<T extends Packet>(@NotNull Key id) {

    private static final @NotNull IdPacketCodec packetCodec = new IdPacketCodec();

    @Contract("_, _ -> new")
    public static @NotNull <T extends Packet> PacketType<T> register(@NotNull Key packetId, @NotNull Codec<ByteBuf, T> codec) {
        PacketType<T> type = new PacketType<>(packetId);
        packetCodec.addPacket(type, codec);
        return type;
    }

    @NotNull
    public static Codec<ByteBuf, Packet> getPacketCodec() {
        return packetCodec;
    }
}

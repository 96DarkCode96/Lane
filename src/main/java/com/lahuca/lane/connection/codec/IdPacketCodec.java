package com.lahuca.lane.connection.codec;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public class IdPacketCodec implements Codec<ByteBuf, Packet> {

    private final @NotNull Map<PacketType<? extends Packet>, Integer> toId = new HashMap<>();
    private final @NotNull List<Codec<ByteBuf, Packet>> byId = new ArrayList<>();

    public <P extends Packet> void addPacket(@NotNull PacketType<P> type, @NotNull Codec<ByteBuf, P> codec) {
        int id = byId.size();
        byId.add((Codec<ByteBuf, Packet>) codec); // TODO Fix generics
        toId.put(type, id);
    }

    @Override
    public Packet decode(ByteBuf stream) {
        int packetId = Codecs.VAR_INT.decode(stream);

        Codec<ByteBuf, ? extends Packet> packetCodec = byId.get(packetId);
        if (packetCodec == null)
            return null; // TODO Log unknown packet

        return packetCodec.decode(stream);
    }

    @Override
    public void encode(ByteBuf stream, Packet value) {
        Integer packetId = toId.get(value.type());
        if (packetId == null)
            throw new IllegalArgumentException("Unknown packet type: " + value.type());

        Codecs.VAR_INT.encode(stream, packetId);
        byId.get(packetId).encode(stream, value);
    }

}

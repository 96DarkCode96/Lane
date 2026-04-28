package com.lahuca.lane.records;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

public record InstanceRecord(@NotNull String id, @NotNull String gameAddress, int gameAddressPort, @NotNull String type,
                             @NotNull Set<UUID> reserved, @NotNull QueueTypeRecord online,
                             @NotNull QueueTypeRecord players, @NotNull QueueTypeRecord playing, boolean isPrivate) {

    public static final @NotNull Codec<ByteBuf, InstanceRecord> CODEC = new Codec<>() {
        @Override
        public InstanceRecord decode(ByteBuf stream) {
            String id = Codecs.STRING.decode(stream);
            String gameAddress = Codecs.STRING.decode(stream);
            int gameAddressPort = Codecs.INT.decode(stream);
            String type = Codecs.STRING.decode(stream);
            Set<UUID> reserved = Codecs.set(Codecs.UUID).decode(stream);
            QueueTypeRecord online = QueueTypeRecord.CODEC.decode(stream);
            QueueTypeRecord players = QueueTypeRecord.CODEC.decode(stream);
            QueueTypeRecord playing = QueueTypeRecord.CODEC.decode(stream);
            boolean isPrivate = stream.readBoolean();

            return new InstanceRecord(id, gameAddress, gameAddressPort, type, reserved, online, players, playing, isPrivate);
        }

        @Override
        public void encode(ByteBuf stream, InstanceRecord value) {
            Codecs.STRING.encode(stream, value.id);
            Codecs.STRING.encode(stream, value.gameAddress);
            stream.writeInt(value.gameAddressPort);
            Codecs.STRING.encode(stream, value.type);
            Codecs.set(Codecs.UUID).encode(stream, value.reserved);
            QueueTypeRecord.CODEC.encode(stream, value.online);
            QueueTypeRecord.CODEC.encode(stream, value.players);
            QueueTypeRecord.CODEC.encode(stream, value.playing);
            stream.writeBoolean(value.isPrivate);
        }
    };

}

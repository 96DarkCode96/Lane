package com.lahuca.lane.connection.packet;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.records.PlayerRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * Sends the instance an update about the player.
 * This should not be sent the other way around, i.e. to the controller.
 * The controller never changes full player objects.
 *
 * @param playerRecord The record to send
 */
public record InstanceUpdatePlayerPacket(@NotNull PlayerRecord playerRecord) implements Packet {

    public static final @NotNull Codec<ByteBuf, InstanceUpdatePlayerPacket> PACKET_CODEC = Codec.composite(
            PlayerRecord.CODEC, InstanceUpdatePlayerPacket::playerRecord,
            InstanceUpdatePlayerPacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.PLAYER_UPDATE;
    }
}

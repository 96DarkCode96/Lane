package com.lahuca.lane.connection.packet;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A packet that is being sent to the Controller to send the given player a message.
 * It must be noted that the message contains a {@link Component}, which needs to be supported by the {@link com.google.gson.Gson} that is used.
 * TranslatableComponents will use the translations provided by the Controller.
 *
 * @param player  the player's UUID
 * @param message the message
 */
public record SendMessagePacket(@NotNull UUID player, @NotNull Component message) implements Packet {

    public static final @NotNull Codec<ByteBuf, SendMessagePacket> PACKET_CODEC = Codec.composite(
            Codecs.UUID, SendMessagePacket::player,
            Codecs.COMPONENT, SendMessagePacket::message,
            SendMessagePacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.SEND_MESSAGE;
    }
}

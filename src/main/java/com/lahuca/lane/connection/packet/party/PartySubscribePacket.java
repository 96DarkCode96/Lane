package com.lahuca.lane.connection.packet.party;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.packet.replicated.ReplicatedSubscribePacket;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * Packet for subscribing to a party.
 * Only from the instance.
 *
 * @param partyId the party ID
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record PartySubscribePacket(long partyId) implements Packet, ReplicatedSubscribePacket<Long> {

    public static final @NotNull Codec<ByteBuf, PartySubscribePacket> PACKET_CODEC = Codec.composite(
            Codecs.LONG, PartySubscribePacket::partyId,
            PartySubscribePacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.PARTY_SUBSCRIBE;
    }

    @Override
    public Long getReplicationId() {
        return partyId;
    }
}

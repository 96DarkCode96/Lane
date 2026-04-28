package com.lahuca.lane.connection.packet.party;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.packet.replicated.ReplicatedUnsubscribePacket;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * Packet for unsubscribing to a party.
 * Only from the instance.
 *
 * @param partyId the party ID
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record PartyUnsubscribePacket(long partyId) implements Packet, ReplicatedUnsubscribePacket<Long> {

    public static final @NotNull Codec<ByteBuf, PartyUnsubscribePacket> PACKET_CODEC = Codec.composite(
            Codecs.LONG, PartyUnsubscribePacket::partyId,
            PartyUnsubscribePacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.PARTY_UNSUBSCRIBE;
    }

    @Override
    public Long getReplicationId() {
        return partyId;
    }
}

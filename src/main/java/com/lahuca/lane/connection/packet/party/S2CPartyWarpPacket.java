package com.lahuca.lane.connection.packet.party;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.packet.replicated.ReplicatedPacket;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

/**
 * @param partyId the party ID
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record S2CPartyWarpPacket(long partyId) implements PartyEventPacket, ReplicatedPacket<Long> {

    public static final @NotNull Codec<ByteBuf, S2CPartyWarpPacket> PACKET_CODEC = Codec.composite(
            Codecs.LONG, S2CPartyWarpPacket::partyId,
            S2CPartyWarpPacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.S2C_PARTY_WARP;
    }

}

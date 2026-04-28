package com.lahuca.lane.connection.packet.party;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.packet.replicated.ReplicatedUpdatePacket;
import com.lahuca.lane.records.PartyRecord;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @param partyId the party ID
 * @author _dark_code_
 * @date 25.04.2026
 **/
public record S2CPartyDenyInvitationPacket(long partyId, @NotNull UUID player,
                                           @NotNull PartyRecord value) implements PartyEventPacket, ReplicatedUpdatePacket<Long, PartyRecord> {

    public static final @NotNull Codec<ByteBuf, S2CPartyDenyInvitationPacket> PACKET_CODEC = Codec.composite(
            Codecs.LONG, S2CPartyDenyInvitationPacket::partyId,
            Codecs.UUID, S2CPartyDenyInvitationPacket::player,
            PartyRecord.CODEC, S2CPartyDenyInvitationPacket::value,
            S2CPartyDenyInvitationPacket::new
    );

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.S2C_PARTY_DENY_INVITATION;
    }

}

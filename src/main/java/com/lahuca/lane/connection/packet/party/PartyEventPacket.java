package com.lahuca.lane.connection.packet.party;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.packet.replicated.ReplicatedPacket;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public interface PartyEventPacket extends Packet, ReplicatedPacket<Long> {
    long partyId();

    @Override
    default Long getReplicationId() {
        return partyId();
    }
}
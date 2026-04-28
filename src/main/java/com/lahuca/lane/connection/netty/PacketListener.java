package com.lahuca.lane.connection.netty;

import com.lahuca.lane.connection.Connection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.request.RequestHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public interface PacketListener {
    void onConnect();

    void handleGenericPacket(@NotNull Packet packet, @Nullable String from);

    void handleRequest(@NotNull RequestHelper helper);

    @NotNull
    Connection getConnection();
}

package com.lahuca.lane;

import com.lahuca.lane.connection.Connection;

import java.io.IOException;

/**
 * Extends the base class {@link Connection} by also providing methods to reconnect the connection when it is closed.
 * The default behaviour of {@link Connection#close()} is to not reconnect.
 */
public interface ReconnectConnection extends Connection {

    /**
     * Tries to connect.
     */
    void connect() throws IOException;

    /**
     * Tries to reconnect the connection.
     * This typically resets to the original state, after which {@link #connect()} is called.
     */
    void reconnect();

    /**
     * Disables reconnecting.
     */
    void disableReconnect();

}

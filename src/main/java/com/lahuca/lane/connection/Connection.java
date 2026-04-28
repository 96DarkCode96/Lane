/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 17-3-2024 at 14:44 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.lane.connection;

import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.Request;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Set;

/**
 * Contains the base class for connections.
 */
public interface Connection {

    /**
     * Initialise the connection by providing a consumer that handles incoming packets.
     *
     * @param listener The packet listener.
     * @throws IOException The exception that may occur during setup of the connection.
     */
    void initialise(@NotNull PacketListener listener) throws IOException;

    /**
     * Closes the connection by sending a close packet and closing the connection.
     */
    void close();

    /**
     * Send a packet over the connection identified by the given destination.
     *
     * @param packet      The packet to send.
     * @param destination The destination of the packet, null meaning the controller.
     */
    void sendPacket(@NotNull Packet packet, @Nullable String destination);

    /**
     * Send a packet over the connection identified by the given destinations.
     *
     * @param destinations The destinations of the packet, null value means the controller.
     * @param packet       The packet to send.
     */
    default void sendPacket(@NotNull Set<String> destinations, @NotNull Packet packet) {
        destinations.forEach(destination -> sendPacket(packet, destination));
    }

    /**
     * Sends a request packet to the given destination, and it handles the response.
     * A request ID is generated that is being used to construct the request packet.
     * The request is saved and forwarded to its destination.
     * The future in the request retrieves the response, by default, it timeouts after 3 seconds.
     * Any generic results are cast by default.
     *
     * @param request request to send
     * @param <D>     the type of the expected raw result.
     * @param <T>     the type of the expected result.
     * @return the request with the future and request ID bundled within it.
     */
    <D, T extends Payload.Response<D>> Request<D, T> sendRequestPacket(@NotNull Payload.Request<T> request, @Nullable String destination);

    /**
     * Sends a request packet to the given destination, and it handles the response.
     * A request ID is generated that is being used to construct the request packet.
     * The request is saved and forwarded to its destination.
     * The future in the request retrieves the response, by default, it timeouts after 3 seconds.
     * Any generic results are cast by default.
     *
     * @param request        request to send
     * @param timeoutSeconds the number of seconds to wait for the response.
     * @param <T>            the type of the expected result.
     * @return the request with the future and request ID bundled within it.
     */
    <D, T extends Payload.Response<D>> Request<D, T> sendRequestPacket(@NotNull Payload.Request<T> request, @Nullable String destination, int timeoutSeconds);

    /**
     * Sends the retrieved response into the requests' future.
     *
     * @param requestId The ID of the request.
     * @param response  The retrieved response.
     * @return True whether a request with this ID exists.
     * Or {@code true} if this invocation caused the CompletableFuture
     * to transition to a completed state, else {@code false}.
     */
    boolean retrieveResponse(long requestId, @NotNull Payload.Response<?> response);

    /**
     * Returns whether this connection is connected.
     *
     * @return True if it is connected.
     */
    boolean isConnected();

}

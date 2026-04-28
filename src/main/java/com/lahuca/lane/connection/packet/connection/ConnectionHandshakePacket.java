/**
 * Developed and created by Lahuca Software Development.
 * <br>
 * Lahuca Software Development
 * Netherlands
 * <a href="lahuca.com">lahuca.com</a>
 * <a href="mailto:info@lahuca.com">info@lahuca.com</a>
 * KvK (Chamber of Commerce): 76521621
 * <br>
 * This file is originally created for Lane on 18-3-2024 at 13:36 UTC+1.
 * <br>
 * Lahuca Software Development owns all rights regarding the code.
 * Modifying, copying, nor publishing without Lahuca Software Development's consent is not allowed.
 * © Copyright Lahuca Software Development - 2024
 */
package com.lahuca.lane.connection.packet.connection;

import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketType;
import com.lahuca.lane.connection.PacketTypes;
import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * First packet sent after establishing connection. Used for authentication and registering an Instance into Controller.
 * Connection is closed if Controller denies authentication or clientId is already used!
 *
 * @param clientId  identifier of client, unique in whole network, should be in format 'ServerType-Instance_Number' (e.g. 'Lobby-1')
 * @param timestamp timestamp included in {@link #challenge}
 * @param challenge authentication hash, used for verifying trusted connection, null if authentication is disabled on Controller
 */
public record ConnectionHandshakePacket(@NotNull String clientId, long timestamp,
                                        @Nullable String challenge) implements ConnectionPacket {

    public static final @NotNull Codec<ByteBuf, ConnectionHandshakePacket> PACKET_CODEC = Codec.composite(
            Codecs.STRING, ConnectionHandshakePacket::clientId,
            Codecs.LONG, ConnectionHandshakePacket::timestamp,
            Codecs.NULL_STRING, ConnectionHandshakePacket::challenge,
            ConnectionHandshakePacket::new
    );

    @NotNull
    public static ConnectionHandshakePacket of(@NotNull String clientId, @Nullable String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        long timestamp = System.currentTimeMillis();
        if (secret == null)
            return new ConnectionHandshakePacket(clientId, timestamp, null);
        return new ConnectionHandshakePacket(clientId, timestamp, generateChallenge(clientId, timestamp, secret));
    }

    @NotNull
    public static String generateChallenge(@NotNull String clientId, long timestamp, @NotNull String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac alg = Mac.getInstance("HmacSHA256");
        alg.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return Base64.getEncoder().encodeToString(alg.doFinal((clientId + ":" + timestamp).getBytes(StandardCharsets.UTF_8)));
    }

    @Override
    public @NotNull PacketType<? extends Packet> type() {
        return PacketTypes.CONNECTION_HANDSHAKE;
    }
}

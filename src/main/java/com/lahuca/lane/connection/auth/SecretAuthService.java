package com.lahuca.lane.connection.auth;

import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author _dark_code_
 * @date 28.04.2026
 **/
public class SecretAuthService implements AuthenticationService {

    private static final @NotNull Logger LOGGER = Logger.getLogger(SecretAuthService.class.getName());
    private final @NotNull Map<String, String> secrets = new ConcurrentHashMap<>();

    public SecretAuthService(@NotNull Map<String, String> secrets) {
        this.secrets.putAll(secrets);
    }

    @Override
    public boolean authenticate(@NotNull String clientId, long timestamp, @Nullable String challenge) {
        if (challenge == null)
            return false;

        String clientCode = this.secrets.get(clientId);
        if (clientCode == null)
            return false;

        String expectedChallenge;
        try {
            expectedChallenge = ConnectionHandshakePacket.generateChallenge(clientId, timestamp, clientCode);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            LOGGER.log(Level.SEVERE, "Failed to check client's authentication challenge.", e);
            return false;
        }

        // Check challenge codes
        return MessageDigest.isEqual(expectedChallenge.getBytes(), challenge.getBytes());
    }

    public void registerSecret(@NotNull String clientId, @NotNull String secret) {
        this.secrets.put(clientId, secret);
    }

    public void unregisterSecret(@NotNull String clientId) {
        this.secrets.remove(clientId);
    }

    public void clearSecrets() {
        this.secrets.clear();
    }

}

package com.lahuca.lane.connection.auth;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 28.04.2026
 **/
@FunctionalInterface
public interface AuthenticationService {
    AuthenticationService NO_AUTH = (clientId, timestamp, challenge) -> true;

    boolean authenticate(@NotNull String clientId, long timestamp, @Nullable String challenge);
}

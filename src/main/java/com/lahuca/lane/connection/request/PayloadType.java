package com.lahuca.lane.connection.request;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public record PayloadType<T extends Payload>(@NotNull PayloadFlow flow, @NotNull Key id) {

    public @NonNull String toString() {
        return flow.name().toLowerCase() + "/" + id;
    }

}

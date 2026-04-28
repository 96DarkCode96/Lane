package com.lahuca.lane.connection.codec;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
@FunctionalInterface
public interface Encoder<S, V> {
    void encode(S stream, V value);
}

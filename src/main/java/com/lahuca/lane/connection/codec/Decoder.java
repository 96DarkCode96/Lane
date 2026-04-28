package com.lahuca.lane.connection.codec;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
@FunctionalInterface
public interface Decoder<S, V> {
    V decode(S stream);
}

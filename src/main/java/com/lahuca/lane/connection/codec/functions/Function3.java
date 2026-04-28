package com.lahuca.lane.connection.codec.functions;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
@FunctionalInterface
public interface Function3<V1, V2, V3, R> {
    R apply(V1 value1, V2 value2, V3 value3);
}

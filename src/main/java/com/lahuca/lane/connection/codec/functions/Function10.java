package com.lahuca.lane.connection.codec.functions;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
@FunctionalInterface
public interface Function10<V1, V2, V3, V4, V5, V6, V7, V8, V9, X, R> {
    R apply(V1 value1, V2 value2, V3 value3, V4 value4, V5 value5, V6 value6, V7 value7, V8 value8, V9 value9, X value10);
}

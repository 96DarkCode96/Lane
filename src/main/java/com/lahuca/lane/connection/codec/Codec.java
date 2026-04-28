package com.lahuca.lane.connection.codec;

import com.lahuca.lane.connection.codec.functions.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public interface Codec<S, V> extends Decoder<S, V>, Encoder<S, V> {
    @Contract("_, _ -> new")
    static <S, V> Codec<S, V> of(@NotNull Encoder<S, V> encoder, @NotNull Decoder<S, V> decoder) {
        return new Codec<>() {
            @Override
            public void encode(S stream, V value) {
                encoder.encode(stream, value);
            }

            @Override
            public V decode(S stream) {
                return decoder.decode(stream);
            }
        };
    }

    @NotNull
    static <B, R, A1> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1, @NotNull Function<A1, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                @NotNull BiFunction<A1, A2, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                    @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                    @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                    @NotNull Function3<A1, A2, A3, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                        @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                        @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                        @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                        @NotNull Function4<A1, A2, A3, A4, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream), codec4.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4, A5> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                            @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                            @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                            @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                            @NotNull Codec<B, A5> codec5, @NotNull Function<R, A5> getter5,
                                                            @NotNull Function5<A1, A2, A3, A4, A5, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream), codec4.decode(stream), codec5.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
                codec5.encode(stream, getter5.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4, A5, A6> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                                @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                                @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                                @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                                @NotNull Codec<B, A5> codec5, @NotNull Function<R, A5> getter5,
                                                                @NotNull Codec<B, A6> codec6, @NotNull Function<R, A6> getter6,
                                                                @NotNull Function6<A1, A2, A3, A4, A5, A6, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream), codec4.decode(stream), codec5.decode(stream), codec6.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
                codec5.encode(stream, getter5.apply(value));
                codec6.encode(stream, getter6.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4, A5, A6, A7> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                                @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                                @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                                @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                                @NotNull Codec<B, A5> codec5, @NotNull Function<R, A5> getter5,
                                                                @NotNull Codec<B, A6> codec6, @NotNull Function<R, A6> getter6,
                                                                @NotNull Codec<B, A7> codec7, @NotNull Function<R, A7> getter7,
                                                                @NotNull Function7<A1, A2, A3, A4, A5, A6, A7, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream),
                        codec4.decode(stream), codec5.decode(stream), codec6.decode(stream), codec7.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
                codec5.encode(stream, getter5.apply(value));
                codec6.encode(stream, getter6.apply(value));
                codec7.encode(stream, getter7.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4, A5, A6, A7, A8> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                                    @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                                    @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                                    @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                                    @NotNull Codec<B, A5> codec5, @NotNull Function<R, A5> getter5,
                                                                    @NotNull Codec<B, A6> codec6, @NotNull Function<R, A6> getter6,
                                                                    @NotNull Codec<B, A7> codec7, @NotNull Function<R, A7> getter7,
                                                                    @NotNull Codec<B, A8> codec8, @NotNull Function<R, A8> getter8,
                                                                    @NotNull Function8<A1, A2, A3, A4, A5, A6, A7, A8, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream),
                        codec4.decode(stream), codec5.decode(stream), codec6.decode(stream), codec7.decode(stream), codec8.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
                codec5.encode(stream, getter5.apply(value));
                codec6.encode(stream, getter6.apply(value));
                codec7.encode(stream, getter7.apply(value));
                codec8.encode(stream, getter8.apply(value));
            }
        };
    }

    @NotNull
    static <B, R, A1, A2, A3, A4, A5, A6, A7, A8, A9, X> Codec<B, R> composite(@NotNull Codec<B, A1> codec1, @NotNull Function<R, A1> getter1,
                                                                        @NotNull Codec<B, A2> codec2, @NotNull Function<R, A2> getter2,
                                                                        @NotNull Codec<B, A3> codec3, @NotNull Function<R, A3> getter3,
                                                                        @NotNull Codec<B, A4> codec4, @NotNull Function<R, A4> getter4,
                                                                        @NotNull Codec<B, A5> codec5, @NotNull Function<R, A5> getter5,
                                                                        @NotNull Codec<B, A6> codec6, @NotNull Function<R, A6> getter6,
                                                                        @NotNull Codec<B, A7> codec7, @NotNull Function<R, A7> getter7,
                                                                        @NotNull Codec<B, A8> codec8, @NotNull Function<R, A8> getter8,
                                                                        @NotNull Codec<B, A9> codec9, @NotNull Function<R, A9> getter9,
                                                                        @NotNull Codec<B, X> codec10, @NotNull Function<R, X> getter10,
                                                                        @NotNull Function10<A1, A2, A3, A4, A5, A6, A7, A8, A9, X, R> factory) {
        return new Codec<>() {
            @Override
            public R decode(B stream) {
                return factory.apply(codec1.decode(stream), codec2.decode(stream), codec3.decode(stream),
                        codec4.decode(stream), codec5.decode(stream), codec6.decode(stream), codec7.decode(stream),
                        codec8.decode(stream), codec9.decode(stream), codec10.decode(stream));
            }

            @Override
            public void encode(B stream, R value) {
                codec1.encode(stream, getter1.apply(value));
                codec2.encode(stream, getter2.apply(value));
                codec3.encode(stream, getter3.apply(value));
                codec4.encode(stream, getter4.apply(value));
                codec5.encode(stream, getter5.apply(value));
                codec6.encode(stream, getter6.apply(value));
                codec7.encode(stream, getter7.apply(value));
                codec8.encode(stream, getter8.apply(value));
                codec9.encode(stream, getter9.apply(value));
                codec10.encode(stream, getter10.apply(value));
            }
        };
    }

    @Contract("_, _ -> new")
    default <B> Codec<S, B> map(@NotNull Function<B, V> encoder, @NotNull Function<V, B> decoder) {
        return Codec.of((stream, value) -> encode(stream, encoder.apply(value)), stream -> decoder.apply(decode(stream)));
    }
}

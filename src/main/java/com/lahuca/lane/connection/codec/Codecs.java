package com.lahuca.lane.connection.codec;

import com.lahuca.lane.connection.Packet;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.IntFunction;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public interface Codecs {
    Codec<ByteBuf, Boolean> BOOL = Codec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    Codec<ByteBuf, Short> SHORT = Codec.of((stream, value) -> stream.writeShort(value), ByteBuf::readShort);
    Codec<ByteBuf, Integer> INT = Codec.of(ByteBuf::writeInt, ByteBuf::readInt);
    Codec<ByteBuf, Integer> VAR_INT = Codec.of(VarIntUtil::write, VarIntUtil::read);
    Codec<ByteBuf, Integer> NULL_INT = nullable(INT);
    Codec<ByteBuf, Long> LONG = Codec.of(ByteBuf::writeLong, ByteBuf::readLong);
    Codec<ByteBuf, Long> NULL_LONG = nullable(LONG);
    Codec<ByteBuf, String> STRING = stringUtf8(32767);
    Codec<ByteBuf, String> NULL_STRING = nullable(STRING);
    Codec<ByteBuf, String> PLAYER_NAME = stringUtf8(16);
    Codec<ByteBuf, Component> COMPONENT = jsonCodec(Component.class);
    Codec<ByteBuf, UUID> UUID = new Codec<>() {
        @Override
        public UUID decode(ByteBuf stream) {
            return new UUID(stream.readLong(), stream.readLong());
        }

        @Override
        public void encode(ByteBuf stream, UUID value) {
            stream.writeLong(value.getMostSignificantBits());
            stream.writeLong(value.getLeastSignificantBits());
        }
    };

    @Contract("_ -> new")
    static Codec<ByteBuf, String> stringUtf8(int maxLength) {
        return new Codec<>() {
            @Override
            public String decode(ByteBuf stream) {
                return UTF8StringUtil.read(stream, maxLength);
            }

            @Override
            public void encode(ByteBuf stream, String value) {
                UTF8StringUtil.write(stream, value, maxLength);
            }
        };
    }

    @Contract("_ -> new")
    static <T> Codec<ByteBuf, T> jsonCodec(@NotNull Class<T> clazz) {
        return new Codec<>() {
            @Override
            public T decode(ByteBuf stream) {
                return Packet.GSON.fromJson(UTF8StringUtil.read(stream, 32767), clazz);
            }

            @Override
            public void encode(ByteBuf stream, T value) {
                UTF8StringUtil.write(stream, Packet.GSON.toJson(value), 32767);
            }
        };
    }

    @Contract("_ -> new")
    static <B extends ByteBuf, T> Codec<B, Optional<T>> optional(@NotNull Codec<B, T> codec) {
        return new Codec<>() {
            @Override
            public Optional<T> decode(B stream) {
                return stream.readBoolean() ? Optional.of(codec.decode(stream)) : Optional.empty();
            }

            @Override
            public void encode(B stream, Optional<T> value) {
                if (value.isPresent()) {
                    stream.writeBoolean(true);
                    codec.encode(stream, value.get());
                } else {
                    stream.writeBoolean(false);
                }
            }
        };
    }

    @Contract("_ -> new")
    static <B extends ByteBuf, T> Codec<B, T> nullable(@NotNull Codec<B, T> codec) {
        return new Codec<>() {
            @Override
            public T decode(B stream) {
                return stream.readBoolean() ? codec.decode(stream) : null;
            }

            @Override
            public void encode(B stream, T value) {
                if (value != null) {
                    stream.writeBoolean(true);
                    codec.encode(stream, value);
                } else {
                    stream.writeBoolean(false);
                }
            }
        };
    }

    @Contract("_ -> new")
    static <B extends ByteBuf, T> Codec<B, Set<T>> set(@NotNull Codec<B, T> codec) {
        return set(codec, HashSet::new);
    }

    @Contract("_, _ -> new")
    static <B extends ByteBuf, T> Codec<B, Set<T>> set(@NotNull Codec<B, T> codec, @NotNull IntFunction<Set<T>> factory) {
        return new Codec<>() {
            @Override
            public Set<T> decode(B stream) {
                int size = Codecs.VAR_INT.decode(stream);
                Set<T> set = factory.apply(size);
                for (int i = 0; i < size; i++)
                    set.add(codec.decode(stream));
                return set;
            }

            @Override
            public void encode(B stream, Set<T> value) {
                Codecs.VAR_INT.encode(stream, value.size());
                value.forEach(val -> codec.encode(stream, val));
            }
        };
    }

    @Contract("_ -> new")
    static <B extends ByteBuf, T> Codec<B, List<T>> list(@NotNull Codec<B, T> codec) {
        return list(codec, ArrayList::new);
    }

    @Contract("_, _ -> new")
    static <B extends ByteBuf, T, L extends List<T>> Codec<B, L> list(@NotNull Codec<B, T> codec, @NotNull IntFunction<L> factory) {
        return new Codec<>() {
            @Override
            public L decode(B stream) {
                int size = Codecs.VAR_INT.decode(stream);
                L list = factory.apply(size);
                for (int i = 0; i < size; i++)
                    list.add(codec.decode(stream));
                return list;
            }

            @Override
            public void encode(B stream, L value) {
                Codecs.VAR_INT.encode(stream, value.size());
                value.forEach(val -> codec.encode(stream, val));
            }
        };
    }

    static <B extends ByteBuf, T> @NotNull Codec<B, T> unit(@NotNull T instance) {
        return new Codec<>() {
            @Override
            public T decode(B stream) {
                return instance;
            }

            @Override
            public void encode(B stream, T value) {
                // ignored
            }
        };
    }

    static <B extends ByteBuf, T extends Enum<T>> @NotNull Codec<B, T> enumeration(@NotNull Class<T> clazz) {
        return new Codec<>() {
            @Override
            public T decode(B stream) {
                return clazz.getEnumConstants()[Codecs.VAR_INT.decode(stream)];
            }

            @Override
            public void encode(B stream, T value) {
                Codecs.VAR_INT.encode(stream, value.ordinal());
            }
        };
    }

    @Contract("_, _ -> new")
    static <B extends ByteBuf, K, V> Codec<B, Map<K, V>> map(@NotNull Codec<B, K> keyCodec, @NotNull Codec<B, V> valueCodec) {
        return map(keyCodec, valueCodec, HashMap::new);
    }

    @Contract("_, _, _ -> new")
    static <B extends ByteBuf, K, V, M extends Map<K, V>> Codec<B, M> map(@NotNull Codec<B, K> keyCodec, @NotNull Codec<B, V> valueCodec, @NotNull IntFunction<M> factory) {
        return new Codec<>() {
            @Override
            public M decode(B stream) {
                int size = Codecs.VAR_INT.decode(stream);
                M map = factory.apply(size);
                for (int i = 0; i < size; i++)
                    map.put(keyCodec.decode(stream), valueCodec.decode(stream));
                return map;
            }

            @Override
            public void encode(B stream, M value) {
                Codecs.VAR_INT.encode(stream, value.size());
                value.forEach((k, v) -> {
                    keyCodec.encode(stream, k);
                    valueCodec.encode(stream, v);
                });
            }
        };
    }
}

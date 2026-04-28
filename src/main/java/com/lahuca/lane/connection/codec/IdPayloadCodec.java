package com.lahuca.lane.connection.codec;

import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public class IdPayloadCodec implements Codec<ByteBuf, Payload> {

    private final @NotNull Map<PayloadType<? extends Payload>, Integer> toId = new HashMap<>();
    private final @NotNull List<Codec<ByteBuf, Payload>> byId = new ArrayList<>();

    public <P extends Payload> void addPayload(@NotNull PayloadType<P> type, @NotNull Codec<ByteBuf, P> codec) {
        if (toId.containsKey(type))
            throw new IllegalStateException("Payload already exists!");
        int id = byId.size();
        byId.add((Codec<ByteBuf, Payload>) codec); // TODO Fix generics
        toId.put(type, id);
    }

    @Override
    public Payload decode(ByteBuf stream) {
        int payloadId = Codecs.VAR_INT.decode(stream);

        Codec<ByteBuf, ? extends Payload> payloadCodec = byId.get(payloadId);
        if (payloadCodec == null)
            return null; // TODO Log unknown payload

        return payloadCodec.decode(stream);
    }

    @Override
    public void encode(ByteBuf stream, Payload value) {
        Integer payloadId = toId.get(value.type());
        if (payloadId == null)
            throw new IllegalArgumentException("Unknown payload type: " + value.type());

        Codecs.VAR_INT.encode(stream, payloadId);
        byId.get(payloadId).encode(stream, value);
    }

}

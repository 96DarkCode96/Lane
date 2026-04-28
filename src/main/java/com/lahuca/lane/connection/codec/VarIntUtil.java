package com.lahuca.lane.connection.codec;

import io.netty.buffer.ByteBuf;

/**
 * @author _dark_code_
 * @date 24.04.2026
 **/
public final class VarIntUtil {

    public static boolean hasContinuationBit(byte data) {
        return (data & 128) == 128;
    }

    public static int read(ByteBuf buffer) {
        int i = 0;
        int i1 = 0;

        byte _byte;
        do {
            _byte = buffer.readByte();
            i |= (_byte & 127) << i1++ * 7;
            if (i1 > 5) {
                throw new RuntimeException("VarInt too big");
            }
        } while (hasContinuationBit(_byte));

        return i;
    }

    public static ByteBuf write(ByteBuf buffer, int value) {
        if ((value & -128) == 0) {
            buffer.writeByte(value);
        } else if ((value & -16384) == 0) {
            int w = (value & 127 | 128) << 8 | value >>> 7;
            buffer.writeShort(w);
        } else {
            writeOld(buffer, value);
        }

        return buffer;
    }

    public static ByteBuf writeOld(ByteBuf buffer, int value) {
        while ((value & -128) != 0) {
            buffer.writeByte(value & 127 | 128);
            value >>>= 7;
        }

        buffer.writeByte(value);
        return buffer;
    }

}

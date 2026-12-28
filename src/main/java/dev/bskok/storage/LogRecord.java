package dev.bskok.storage;

import java.nio.ByteBuffer;

/**
 * This is supposed to be only used by the partition in a context where
 * a partition decides the offset and is also able to construct this DTO during fetch
 * @param offset this is decided and written by partition
 * @param payload raw bytes of a stored record
 */
public record LogRecord(long offset, byte[] payload) {

    ByteBuffer serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(
                Long.BYTES + Integer.BYTES + payload.length
        );

        buffer.putLong(offset);
        buffer.putInt(payload.length);
        buffer.put(payload);
        return buffer;
    }
}

package dev.bskok.storage.files;

import java.nio.ByteBuffer;

/**
 * This is supposed to be only used by the partition in a context where
 * a partition decides the offset and is also able to construct this DTO during fetch
 * @param offset this is decided and written by partition
 * @param payload raw bytes of a stored record
 */
public record LogRecord(long offset, byte[] payload) {

    public ByteBuffer toByteBuffer() {
        ByteBuffer buffer = ByteBuffer.allocate(size());

        // header
        buffer.putLong(offset);
        buffer.putInt(payload.length);
        // "body"
        buffer.put(payload);

        // flip resets position to 0 and sets limit to the number of bytes written
        return buffer.flip();
    }

    public int size() {
        // offset, payload length, payload
        return Long.BYTES + Integer.BYTES + payload.length;
    }
}

package dev.bskok.storage.files;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * This is supposed to be only used by the partition in a context where
 * a partition decides the offset and is also able to construct this DTO during fetch
 * @param offset this is decided and written by partition
 * @param payload raw bytes of a stored record
 */
public record LogRecord(long offset, byte[] payload) {
    public static final int HEADER_BYTES = Long.BYTES + Integer.BYTES; // 12 bytes
    public static final int MAX_LOG_RECORD_SIZE_BYTES = 1024 * 1024; // 1 MB
    public static final int MAX_PAYLOAD_SIZE_BYTES = MAX_LOG_RECORD_SIZE_BYTES - LogRecord.HEADER_BYTES;

    public ByteBuffer toByteBuffer() {
        ByteBuffer buffer = ByteBuffer.allocate(size());

        // header
        buffer.putLong(offset);
        buffer.putInt(payload.length); // so we can allocate a buffer for reading the record
        // "body"
        buffer.put(payload);

        // .flip() resets position to 0 and sets limit to the number of bytes written
        // this is how the ByteBuffer works and has two modes (write/read). When you are done with one operation,
        // you are expected to reset the position pointer = flipping the mode.
        return buffer.flip();
    }

    public int size() {
        // offset, payload length, payload
        return HEADER_BYTES + payload.length;
    }

    @Override
    public String toString() {
        return "LogRecord{" +
                "offset=" + offset +
                ", payload=" + Arrays.toString(payload) +
                '}';
    }
}

package dev.bskok.storage.files;

import java.nio.ByteBuffer;

public record OffsetIndexRecord(long offset, long bytePosition) {

    public static final int BYTES  = 2 * Long.BYTES;

    public ByteBuffer toByteBuffer() {
        // always 16 bytes, so we can do compute index position by:
        // indexPosition = (offset - baseOffset) * 16
        // the base offset is the beginning of our segment (first logical offset)

        // real Kafka uses sparse offset, but for now this is simpler to implement
        ByteBuffer buffer = ByteBuffer.allocate(BYTES);
        buffer.putLong(offset);
        buffer.putLong(bytePosition);
        return buffer.flip();
    }

    public static OffsetIndexRecord fromByteBuffer(ByteBuffer byteBuffer) {
        if (byteBuffer.remaining() != BYTES) {
            throw new IllegalArgumentException("Byte buffer has unexpected size");
        }

        long offset = byteBuffer.getLong();
        long bytePosition = byteBuffer.getLong();
        return new OffsetIndexRecord(offset, bytePosition);
    }
}

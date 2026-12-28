package dev.bskok.storage.files;

import java.nio.ByteBuffer;

public record OffsetIndex(long offset, long bytePosition) {
    public ByteBuffer toByteBuffer() {
        // always 16 bytes, so we can do compute index position by:
        // indexPosition = (offset - baseOffset) * 16
        // the base offset is the beginning of our segment (first logical offset)

        // real Kafka uses sparse offset, but for now this is simpler to implement
        ByteBuffer buffer = ByteBuffer.allocate(size());
        buffer.putLong(offset);
        buffer.putLong(bytePosition);
        return buffer.flip();
    }

    public int size() {
        // offset, byte position
        return Long.BYTES + Long.BYTES;
    }
}

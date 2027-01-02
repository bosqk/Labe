package dev.bskok.storage.broker;

import dev.bskok.storage.files.LogRecord;
import dev.bskok.storage.files.OffsetIndexRecord;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Segment implements Closeable {

    // log = raw byte data of records (with offsets)
    // index = partition offset -> byte position

    private final FileChannel logChannel;
    private final FileChannel indexChannel;

    private final long baseOffset;
    private long lastOffset;
    private long sizeBytes = 0; // in the log file

    public Segment(Path partitionDir, long baseOffset) throws IOException {
        this.baseOffset = baseOffset;
        this.lastOffset = baseOffset - 1;
        Path logPath = partitionDir.resolve(baseOffset + ".log");
        Path lookupIndexPath = partitionDir.resolve(baseOffset + ".index");

        // CREATE_NEW option throws if the file already exists on the FS, so I swapped to CREATE for testing
        // TODO(bskok): replace with CREATE_NEW when there's reconstruction from disk implemented
        this.logChannel =
                FileChannel.open(logPath, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
        try {
            this.indexChannel = FileChannel.open(
                    lookupIndexPath, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
        } catch (IOException e) {
            try {
                logChannel.close();
            } catch (IOException closeException) {
                e.addSuppressed(closeException);
            }
            throw e;
        }
    }

    // I only care about write errors which are thrown as exceptions
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public synchronized void write(LogRecord record) throws IOException {
        ByteBuffer recordBuffer = record.toByteBuffer();
        // position is where this record begins (end of prev record)
        ByteBuffer indexBuffer = new OffsetIndexRecord(record.offset(), logChannel.position()).toByteBuffer();

        while (recordBuffer.hasRemaining()) {
            logChannel.write(recordBuffer);
        }

        while (indexBuffer.hasRemaining()) {
            indexChannel.write(indexBuffer);
        }
        sizeBytes = logChannel.position();
        lastOffset = record.offset();
    }

    public LogRecord readRecordFromOffset(long offset) throws IOException {
        if (offset < baseOffset || offset > lastOffset) {
            throw new IllegalArgumentException("Offset out of bounds");
        }
        OffsetIndexRecord recordIndex = getIndexRecordForOffset(offset);

        // first read the header which contains the payload size
        ByteBuffer headerBuffer = ByteBuffer.allocate(LogRecord.HEADER_BYTES);
        readFullyIntoBuffer(logChannel, recordIndex.bytePosition(), headerBuffer);
        headerBuffer.flip();

        long recordOffset = headerBuffer.getLong();
        if (recordOffset != offset) {
            throw new IOException("read offset and actual offset mismatch");
        }
        int payloadSize = headerBuffer.getInt();
        if (payloadSize < 0 || payloadSize > LogRecord.MAX_PAYLOAD_SIZE_BYTES) {
            throw new IOException("Invalid payload size: " + payloadSize);
        }

        // now we can read payload into memory since we know the payload size at this point
        byte[] payload = new byte[payloadSize];
        // ByteBuffer.wrap uses payload array as the backend and automatically populates it as well, so no need for
        // get(...)
        readFullyIntoBuffer(logChannel, recordIndex.bytePosition() + LogRecord.HEADER_BYTES, ByteBuffer.wrap(payload));

        return new LogRecord(recordOffset, payload);
    }

    private OffsetIndexRecord getIndexRecordForOffset(long offset) throws IOException {
        long positionInIndexFile = (offset - baseOffset) * OffsetIndexRecord.BYTES;
        ByteBuffer recordBuffer = ByteBuffer.allocate(OffsetIndexRecord.BYTES);
        readFullyIntoBuffer(indexChannel, positionInIndexFile, recordBuffer);
        recordBuffer.flip();

        return OffsetIndexRecord.fromByteBuffer(recordBuffer);
    }

    /**
     * The reason for this is that the byte buffer might not be read in a single go. In such cases its position is
     * advanced, and we need to account for it while calling channel.read(...)
     */
    private void readFullyIntoBuffer(FileChannel channel, long position, ByteBuffer byteBuffer) throws IOException {
        while (byteBuffer.hasRemaining()) {
            int readBytes = channel.read(byteBuffer, position + byteBuffer.position());
            if (readBytes == -1) {
                throw new EOFException("Unexpected end of file");
            }
        }
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public long getLastOffset() {
        return lastOffset;
    }

    @Override
    @SuppressWarnings("EmptyTryBlock")
    public void close() throws IOException {
        try (logChannel;
                indexChannel) {
            // java closes these
        }
    }
}

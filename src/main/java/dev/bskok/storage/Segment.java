package dev.bskok.storage;

import dev.bskok.storage.files.LogRecord;
import dev.bskok.storage.files.OffsetIndex;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

public class Segment {

    private final File log; // raw byte data of records (with offsets)
    private final File lookupIndex; // partition offset -> byte position

    private long sizeBytes = 0; // in the log file

    public Segment(File partitionDir, long startOffset) throws IOException {
        this.log = new File(partitionDir, startOffset + ".log");
        this.lookupIndex = new File(partitionDir, startOffset + ".index");

        // TODO: try to implement a simple error-prone impl for creating segment files
        log.createNewFile();
        lookupIndex.createNewFile();
    }

    public synchronized void write(LogRecord record) {
        ByteBuffer recordBuffer = record.toByteBuffer();
        try (var logChannel = FileChannel.open(log.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND);
             var indexChannel = FileChannel.open(lookupIndex.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)
        ) {
            // position is where this record begins (end of prev record)
            ByteBuffer indexBuffer = new OffsetIndex(record.offset(), logChannel.position()).toByteBuffer();

            while (recordBuffer.hasRemaining()) {
                logChannel.write(recordBuffer);
            }

            sizeBytes = logChannel.size();
            while (indexBuffer.hasRemaining()) {
                indexChannel.write(indexBuffer);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public long getSizeBytes() {
        return sizeBytes;
    }
}

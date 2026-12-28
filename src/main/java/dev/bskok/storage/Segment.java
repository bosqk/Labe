package dev.bskok.storage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Segment {

    private final File log;
    private final File lookupIndex;
    private final File timestampIndex;

    private int sizeBytes = 0; // in the log file

    public Segment(File partitionDir, int segmentIndex) throws IOException {
        this.log = new File(partitionDir, segmentIndex + ".log");
        this.lookupIndex = new File(partitionDir, segmentIndex + ".index");
        this.timestampIndex = new File(partitionDir, segmentIndex + ".timeindex");

        // TODO: try to implement a simple error-prone impl for creating segment files
        log.createNewFile();
        lookupIndex.createNewFile();
        timestampIndex.createNewFile();
    }

    public void write(long offset, byte[] payload) {
        ByteBuffer record = new LogRecord(offset, payload).serialize();
        try(var channel = FileChannel.open(log.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
//            long position = channel.position();
//            channel.write(record);
//            sizeBytes += record.position();

            // TODO: figure out how to manage this using ByteBuffer and disk files
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int getSizeBytes() {
        return sizeBytes;
    }
}

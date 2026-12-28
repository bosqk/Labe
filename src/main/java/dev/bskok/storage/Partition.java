package dev.bskok.storage;

import dev.bskok.storage.files.LogRecord;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Partition {

    private static final File TMP_DIRECTORY = new File(System.getProperty("java.io.tmpdir"));
    private static final int SEGMENT_BYTES_THRESHOLD = 1024 * 1024 * 1024; // 1 GB

    // these stay the same per partition
    private final int index;
    private final File partitionDir;

    // running segment state (the open one)
    // TODO: reconstruct on restart
    private Segment currentSegment;
    private long writeOffset = 0;

    // to find a segment for an offset:
    // segment = segments.floorEntry(offset).getValue();
    private final NavigableMap<Long, Segment> startingOffsets = new TreeMap<>();

    public Partition(String topic, int partitionIndex) throws IOException {
        this.partitionDir = new File(TMP_DIRECTORY, topic + "-" + partitionIndex);
        this.index = partitionIndex;
        initFileStructure();
    }

    private void initFileStructure() throws IOException {
        if (partitionDir.exists()) {
            throw new IOException("Partition already exists");
        }
        Files.createDirectories(partitionDir.toPath());
        currentSegment = new Segment(partitionDir, 0);
        startingOffsets.put(0L, currentSegment);
    }

    public synchronized void append(byte[] payload) throws IOException {
        var record = new LogRecord(writeOffset, payload);
        boolean segmentTooLarge =
                currentSegment.getSizeBytes() > 0 &&
                currentSegment.getSizeBytes() + record.size() > SEGMENT_BYTES_THRESHOLD;

        if (segmentTooLarge) {
            currentSegment = new Segment(partitionDir, writeOffset);
            startingOffsets.put(writeOffset, currentSegment);
        }
        currentSegment.write(record);
        writeOffset++;
    }

    public int getIndex() {
        return index;
    }
}

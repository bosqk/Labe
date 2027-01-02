package dev.bskok.storage.broker;

import static dev.bskok.storage.StorageValues.MAX_SEGMENT_SIZE_BYTES;

import dev.bskok.storage.files.LogRecord;
import dev.bskok.utils.IOUtils;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Partition implements Closeable {

    private static final Path ROOT_DIR_PATH = Path.of(System.getProperty("java.io.tmpdir"));

    // these stay the same per partition
    private final int index;
    private final Path partitionDir;

    // running segment state (the open one)
    // TODO: reconstruct on restart
    private Segment currentSegment;
    private long writeOffset = 0; // = next available offset, not the last written

    // to find a segment for an offset:
    // segment = segments.floorEntry(offset).getValue();
    private final NavigableMap<Long, Segment> startingOffsets = new TreeMap<>();

    public Partition(String topic, int partitionIndex) throws IOException {
        this.partitionDir = ROOT_DIR_PATH.resolve(topic + "-" + partitionIndex);
        this.index = partitionIndex;
        initFileStructure();
    }

    private void initFileStructure() throws IOException {
        Files.createDirectories(partitionDir);
        // for this let this fail if there's a file existing, later I will add reconstruction from disk
        currentSegment = new Segment(partitionDir, 0);
        startingOffsets.put(0L, currentSegment);
    }

    public synchronized void write(byte[] payload) throws IOException {
        var record = new LogRecord(writeOffset, payload);
        boolean segmentTooLarge = currentSegment.getSizeBytes() > 0
                && currentSegment.getSizeBytes() + record.size() > MAX_SEGMENT_SIZE_BYTES;

        if (segmentTooLarge) {
            currentSegment = new Segment(partitionDir, writeOffset);
            startingOffsets.put(writeOffset, currentSegment);
        }
        currentSegment.write(record);
        writeOffset++;
    }

    public List<LogRecord> read(long startOffset, int numberOfRecords) throws IOException {
        if (startOffset < 0 || numberOfRecords < 0) {
            return Collections.emptyList();
        }
        List<LogRecord> records = new ArrayList<>(numberOfRecords);
        Segment readSegment = null;
        for (long readOffset = startOffset;
                readOffset < startOffset + numberOfRecords && readOffset < writeOffset;
                readOffset++) {
            if (readSegment == null || readOffset > readSegment.getLastOffset()) {
                // floorEntry finds the lower bound (binary search with left return)
                var entry = startingOffsets.floorEntry(readOffset);
                if (entry == null) {
                    break;
                }
                readSegment = entry.getValue();
            }

            LogRecord record = readSegment.readRecordFromOffset(readOffset);
            records.add(record);
        }

        return records;
    }

    @Override
    public void close() throws IOException {
        IOUtils.closeAll(startingOffsets.values());
    }
}

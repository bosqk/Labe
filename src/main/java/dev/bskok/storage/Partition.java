package dev.bskok.storage;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Partition {

    private static final File TMP_DIRECTORY = new File(System.getProperty("java.io.tmpdir"));
    private static final int SEGMENT_BYTES_THRESHOLD = 1024 * 1024 * 1024; // 1 GB

    // these stay the same per partition
    private final int index;
    private final File partitionDir;

    // running segment state
    private int segmentIndex = 0;
    private long writeOffset = 0;

    private Segment currentSegment;

    // max offset -> segment index (do I need that?)
    private final Map<Long, Integer> endingOffsets = new HashMap<>();

    public Partition(String topic, int partitionIndex) throws IOException {
        this.partitionDir = new File(TMP_DIRECTORY, topic + "-" + partitionIndex);
        this.index = partitionIndex;
        initFileStructure();
    }

    private void initFileStructure() throws IOException {
        if (partitionDir.exists()) {
            return;
        }
        if (partitionDir.mkdir()) {
            this.currentSegment = new Segment(partitionDir, 0);
        }
    }

    public void append(byte[] payload) throws IOException {
        if (currentSegment.getSizeBytes() > SEGMENT_BYTES_THRESHOLD) {
            // store last recorded offset per segment, so I can look up later
            // and also have dynamic segment sizes when a new record doesn't fit it anymore
            endingOffsets.put(writeOffset, segmentIndex);
            currentSegment = new Segment(partitionDir, ++segmentIndex);
        }
        currentSegment.write(++writeOffset, payload);
    }

    public int getIndex() {
        return index;
    }
}

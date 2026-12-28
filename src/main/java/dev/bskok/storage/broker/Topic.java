package dev.bskok.storage.broker;

import dev.bskok.storage.exceptions.PartitionNotFoundException;
import dev.bskok.utils.IOUtils;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Topic implements Closeable {
    private final String name;
    private final List<Partition> partitions;

    public Topic(String name, int partitionCount) throws IOException {
        this.name = name;
        this.partitions = new ArrayList<>(partitionCount);

        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new Partition(name, i));
        }
    }

    public Partition getPartition(int partitionIndex) {
        if (partitionIndex < 0 || partitionIndex >= partitions.size()) {
            throw new PartitionNotFoundException("Invalid partition index: " + partitionIndex);
        }
        return partitions.get(partitionIndex);
    }

    @Override
    public void close() throws IOException {
        IOUtils.closeAll(partitions);
    }
}

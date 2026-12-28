package dev.bskok.storage;

import java.io.IOException;
import java.util.*;

public class DiskStorageBroker implements StorageBroker {

    // can I index differently, so I don't have to do a linear search each time?
    private final Map<String, List<Partition>> topics = new HashMap<>();

    @Override
    public void createTopic(String name, int partitionCount) throws IOException {
        for (int i = 0; i < partitionCount; i++) {
            // constructor also creates the initial file structure per partition
            Partition createdPartition = new Partition(name, i);
            topics.computeIfAbsent(name, _ -> new ArrayList<>()).add(createdPartition);
        }
    }

    @Override
    public void produce(String topic, int partition, byte[] payload) {
    }

    @Override
    public List<LogRecord> fetch(String topic, int partition, long offset, int records) {
        return List.of();
    }

    private Optional<Partition> findPartitionForTopic(String topic, int partitionIndex) {
        return topics.get(topic).stream().filter(p -> p.getIndex() == partitionIndex).findFirst();
    }
}

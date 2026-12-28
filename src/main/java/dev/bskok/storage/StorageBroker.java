package dev.bskok.storage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface StorageBroker {
    void createTopic(String name, int partitionCount) throws IOException;
    void produce(String topic, int partition, byte[] payload);
    List<LogRecord> fetch(String topic, int partition, long offset, int records);
}

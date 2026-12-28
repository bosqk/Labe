package dev.bskok.storage;

import dev.bskok.storage.files.LogRecord;

import java.io.IOException;
import java.util.List;

public interface StorageBroker {
    void createTopic(String name, int partitionCount) throws IOException;
    void produce(String topic, int partition, byte[] payload) throws IOException;
    List<LogRecord> fetch(String topic, int partition, long offset, int records);
}

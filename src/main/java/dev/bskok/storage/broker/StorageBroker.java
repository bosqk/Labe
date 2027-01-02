package dev.bskok.storage.broker;

import dev.bskok.storage.exceptions.StorageException;
import dev.bskok.storage.files.LogRecord;
import java.util.List;

// maybe I can add implementation for in-memory broker
public interface StorageBroker extends AutoCloseable {
    void createTopic(String name, int partitionCount) throws StorageException;

    void write(String topic, int partition, byte[] payload) throws StorageException;

    List<LogRecord> fetch(String topic, int partition, long offset, int records);
}

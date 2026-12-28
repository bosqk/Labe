package dev.bskok.storage;

import dev.bskok.storage.exceptions.StorageException;
import dev.bskok.storage.files.LogRecord;

import java.io.IOException;
import java.util.List;

// maybe I can add implementation for in-memory broker
public interface StorageBroker {
    void createTopic(String name, int partitionCount) throws StorageException;
    void produce(String topic, int partition, byte[] payload) throws StorageException;
    List<LogRecord> fetch(String topic, int partition, long offset, int records);
}

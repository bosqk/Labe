package dev.bskok.storage;

import dev.bskok.storage.exceptions.RecordTooLargeException;
import dev.bskok.storage.exceptions.StorageException;
import dev.bskok.storage.exceptions.TopicAlreadyExistsException;
import dev.bskok.storage.exceptions.TopicNotFoundException;
import dev.bskok.storage.files.LogRecord;

import java.io.IOException;
import java.util.*;

public class DiskStorageBroker implements StorageBroker {
    private static final int MAX_RECORD_SIZE = 1024 * 1024;

    private final Map<String, Topic> topics = new HashMap<>();

    @Override
    public void createTopic(String name, int partitionCount) throws StorageException {
        if (topics.containsKey(name)) {
            throw new TopicAlreadyExistsException("Topic already exists: " + name);
        }
        try {
            topics.put(name, new Topic(name, partitionCount));
        } catch (IOException ex) {
            throw new StorageException("Failed to create topic=" + name, ex);
        }
    }

    @Override
    public void produce(String topicName, int partition, byte[] payload) throws StorageException {
        validateRecordPayload(payload);
        var targetTopic = topics.get(topicName);
        if (targetTopic == null) {
            throw new TopicNotFoundException("Topic has not been found: " + topicName);
        }
        try {
            targetTopic.getPartition(partition).append(payload);
        } catch (IOException ex) {
            throw new StorageException("Failed to produce to partition=" + partition, ex);
        }
    }

    @Override
    public List<LogRecord> fetch(String topic, int partition, long offset, int records) {
        return List.of();
    }

    private void validateRecordPayload(byte[] payload) throws RecordTooLargeException {
        // TODO: maybe have a static const class for this shit
        long recordSize = Long.BYTES + Integer.BYTES + (long) payload.length;
        if (recordSize > MAX_RECORD_SIZE) {
            throw new RecordTooLargeException("Record exceeds maximum size");
        }
    }
}

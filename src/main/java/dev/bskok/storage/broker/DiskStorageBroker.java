package dev.bskok.storage.broker;

import dev.bskok.storage.exceptions.RecordTooLargeException;
import dev.bskok.storage.exceptions.StorageException;
import dev.bskok.storage.exceptions.TopicAlreadyExistsException;
import dev.bskok.storage.exceptions.TopicNotFoundException;
import dev.bskok.storage.files.LogRecord;
import dev.bskok.utils.IOUtils;

import java.io.Closeable;
import java.io.IOException;
import java.util.*;

public class DiskStorageBroker implements StorageBroker, Closeable {
    private final Map<String, Topic> topics = new HashMap<>();

    @Override
    public void createTopic(String name, int partitionCount) throws StorageException {
        if (topics.containsKey(name)) {
            throw new TopicAlreadyExistsException("Topic already exists: " + name);
        }
        try {
            topics.put(name, new Topic(name, partitionCount));
        } catch (IOException ex) {
            throw new StorageException("Failed to create topic=" + name + " because:" + ex.getMessage(), ex);
        }
    }

    @Override
    public void write(String topicName, int partition, byte[] payload) throws StorageException {
        validateRecordPayload(payload);
        var targetTopic = topics.get(topicName);
        if (targetTopic == null) {
            throw new TopicNotFoundException("Topic has not been found: " + topicName);
        }
        try {
            targetTopic.getPartition(partition).write(payload);
        } catch (IOException ex) {
            throw new StorageException("Failed to produce to partition=" + partition, ex);
        }
    }

    @Override
    public List<LogRecord> fetch(String topic, int partition, long offset, int records) throws StorageException {
        try {
            return topics.get(topic).getPartition(partition).read(offset, records);
        } catch (IOException ex) {
            throw new StorageException("Failed to read from topic: " + topic, ex);
        }
    }

    private void validateRecordPayload(byte[] payload) throws RecordTooLargeException {
        long recordSize = Long.BYTES + Integer.BYTES + (long) payload.length;
        if (recordSize > LogRecord.MAX_LOG_RECORD_SIZE_BYTES) {
            throw new RecordTooLargeException("Record exceeds maximum size");
        }
    }

    @Override
    public void close() throws StorageException {
        try {
            IOUtils.closeAll(topics.values());
        } catch (IOException ex) {
            throw new StorageException("Failure during resource closing", ex);
        }
    }
}

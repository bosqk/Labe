package dev.bskok.storage;

public final class StorageValues {
    private StorageValues() {}

    public static final int MAX_RECORD_SIZE = 1024 * 1024; // 1 MB
    public static final int MAX_SEGMENT_SIZE = 1024 * 1024 * 1024; // 1 GB
}

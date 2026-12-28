package dev.bskok.storage.exceptions;

public class PartitionNotFoundException extends RuntimeException {
    public PartitionNotFoundException(String message) {
        super(message);
    }
}

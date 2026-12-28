package dev.bskok.storage.exceptions;

import java.io.IOException;

public class StorageException extends RuntimeException {
    public StorageException(String message, IOException ex) {
        super(message, ex);
    }
}

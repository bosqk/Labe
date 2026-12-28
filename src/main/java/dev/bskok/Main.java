package dev.bskok;

import dev.bskok.storage.broker.DiskStorageBroker;
import dev.bskok.storage.broker.StorageBroker;
import dev.bskok.storage.exceptions.StorageException;

import java.nio.charset.StandardCharsets;

public class Main {
    static void main() {
        StorageBroker broker = new DiskStorageBroker();
        try {
            broker.createTopic("boris", 5);
            broker.write("boris", 0, "something cool\n".getBytes(StandardCharsets.UTF_8));
        } catch (StorageException ex) {
            System.out.println("we're fucked");
        }
    }
}

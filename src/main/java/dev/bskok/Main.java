package dev.bskok;

import dev.bskok.storage.DiskStorageBroker;
import dev.bskok.storage.StorageBroker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Main {
    static void main() {
        StorageBroker broker = new DiskStorageBroker();
        try {
            broker.createTopic("boris", 5);
            broker.produce("boris", 0, "something cool\n".getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            System.out.println("we're fucked");
        }
    }
}

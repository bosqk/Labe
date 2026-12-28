package dev.bskok;

import dev.bskok.storage.DiskStorageBroker;
import dev.bskok.storage.StorageBroker;

import java.io.IOException;

public class Main {
    static void main() {
        StorageBroker broker = new DiskStorageBroker();
        try {
            broker.createTopic("boris", 5);
        } catch (IOException ex) {
            System.out.println("we're fucked");
        }
    }
}

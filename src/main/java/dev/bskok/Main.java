package dev.bskok;

import dev.bskok.storage.broker.DiskStorageBroker;
import dev.bskok.storage.broker.StorageBroker;
import dev.bskok.storage.exceptions.StorageException;

import java.nio.charset.StandardCharsets;

public class Main {
    static void main() {
        try (var broker = new DiskStorageBroker()){
            broker.createTopic("boris", 5);
            broker.write("boris", 0, "something cool\n".getBytes(StandardCharsets.UTF_8));
            broker.write("boris", 1, "something not cool\n".getBytes(StandardCharsets.UTF_8));

            var records = broker.fetch("boris", 0, 0, 1);
            records.forEach(System.out::println);

            var first = records.getFirst();
            System.out.println(new String(first.payload(), StandardCharsets.UTF_8));
        } catch (StorageException ex) {
            System.out.println(ex);
        }
    }
}

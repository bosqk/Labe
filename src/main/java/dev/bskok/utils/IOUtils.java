package dev.bskok.utils;

import java.io.Closeable;
import java.io.IOException;

public class IOUtils {
    /**
     * If closing a resource fails, I don't want it to prevent closing the rest of them
     */
    public static void closeAll(Iterable<? extends Closeable> resources) throws IOException {
        IOException cause = null;
        for (var resource : resources) {
            try {
                resource.close();
            } catch (IOException e) {
                if (cause == null) {
                    cause = e;
                } else {
                    cause.addSuppressed(e);
                }
            }
        }
        if (cause != null) {
            throw cause;
        }
    }
}

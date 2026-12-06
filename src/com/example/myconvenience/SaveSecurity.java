package com.example.myconvenience;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;

final class SaveSecurity {
    private static final long MAX_BYTES = 64L * 1024 * 1024;

    private static ObjectInputFilter.Status filter(ObjectInputFilter.FilterInfo info) {
        if (info.depth() > 20 || info.references() > 2000000 ||
                info.streamBytes() > MAX_BYTES || info.arrayLength() > 1000000) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> type = info.serialClass();
        if (type == null) return ObjectInputFilter.Status.UNDECIDED;
        if (type == GameData.class || type == Product.class ||
                type == GameData.History.class || type == GameData.Daily.class ||
                type == GameData.Effect.class || type == ArrayList.class ||
                type == String.class || type == Product[].class ||
                type == Object[].class || type == int[].class || type == long[].class) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }

    static GameData read(Path path) throws IOException, ClassNotFoundException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.size(path) > MAX_BYTES) {
            throw new IOException("Invalid save file");
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS))) {
            in.setObjectInputFilter(SaveSecurity::filter);
            Object value = in.readObject();
            if (!(value instanceof GameData data)) throw new InvalidObjectException("Invalid save type");
            return data;
        }
    }
}

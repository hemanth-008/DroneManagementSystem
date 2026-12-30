package com.smartdrone.storage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileRepository<T> implements Repository<T> {
    private final Path file;

    public FileRepository(Path file) {
        this.file = file;
    }

    @SuppressWarnings("unchecked")
    public T load() throws IOException {
        if (!Files.exists(file)) { return null; }
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            return (T) input.readObject();
        } catch (ClassNotFoundException error) {
            throw new IOException("A saved class could not be read.", error);
        }
    }

    public void save(T value) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporary = file.resolveSibling(file.getFileName().toString() + ".tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temporary))) {
                output.writeObject(value);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public Path backupCorrupt() throws IOException {
        long stamp = System.currentTimeMillis();
        Path backup = file.resolveSibling(file.getFileName().toString() + ".corrupt-" + stamp);
        int suffix = 1;
        while (Files.exists(backup)) {
            backup = file.resolveSibling(file.getFileName().toString() + ".corrupt-" + stamp + "-" + suffix);
            suffix++;
        }
        Files.move(file, backup);
        return backup;
    }
}

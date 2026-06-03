package com.smarthospital.common.serialization;

import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * File handling + Java serialization for report snapshots.
 */
@Service
public class SnapshotFileService {

    public Path saveSnapshot(ReportSnapshot snapshot, Path directory) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(snapshot.reportId() + ".snapshot");
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeObject(snapshot);
        }
        return file;
    }

    @SuppressWarnings("unchecked")
    public Optional<ReportSnapshot> loadSnapshot(Path file) {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            return Optional.of((ReportSnapshot) in.readObject());
        } catch (IOException | ClassNotFoundException e) {
            return Optional.empty();
        }
    }
}

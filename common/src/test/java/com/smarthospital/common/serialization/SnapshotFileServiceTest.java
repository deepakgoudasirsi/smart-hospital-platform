package com.smarthospital.common.serialization;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SnapshotFileServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsSerializableSnapshot() throws Exception {
        SnapshotFileService service = new SnapshotFileService();
        ReportSnapshot original = new ReportSnapshot(
                UUID.randomUUID().toString(),
                "TEST",
                Instant.now(),
                Map.of("count", 42)
        );

        Path file = service.saveSnapshot(original, tempDir);
        ReportSnapshot loaded = service.loadSnapshot(file).orElseThrow();

        assertEquals(original.reportId(), loaded.reportId());
        assertEquals(42, loaded.metrics().get("count"));
    }
}

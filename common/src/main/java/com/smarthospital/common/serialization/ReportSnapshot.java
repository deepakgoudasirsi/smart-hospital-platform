package com.smarthospital.common.serialization;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;

/**
 * Serializable report snapshot for file persistence (Java Serialization API).
 */
public record ReportSnapshot(
        String reportId,
        String reportType,
        Instant generatedAt,
        Map<String, Object> metrics
) implements Serializable {

    private static final long serialVersionUID = 1L;
}

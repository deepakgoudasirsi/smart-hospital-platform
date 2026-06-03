package com.smarthospital.common.export;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CSV file export utility (file handling).
 */
@Service
public class CsvExportService {

    public String toCsv(List<String> headers, List<List<String>> rows) {
        String headerLine = String.join(",", headers);
        String body = rows.stream()
                .map(row -> row.stream().map(this::escape).collect(Collectors.joining(",")))
                .collect(Collectors.joining("\n"));
        return headerLine + "\n" + body;
    }

    public Path writeCsvFile(Path path, List<String> headers, List<List<String>> rows) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, toCsv(headers, rows), StandardCharsets.UTF_8);
        return path;
    }

    private String escape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public final class TextFileProcessor {
    private static final String EXPECTED_HEADER =
            "id;title;category;estimatedHours;status";
    private static final Set<String> VALID_STATUSES =
            Set.of("CREATED", "IN_PROGRESS", "READY", "DONE");

    private final BatchProcessor<Path, Integer> processor = new BatchProcessor<>();

    public List<TaskResult<Integer>> processSequentially(List<Path> files) {
        return processor.processSequentially(files, this::countValidRecords);
    }

    public List<TaskResult<Integer>> processConcurrently(
            List<Path> files,
            ExecutorService executor) throws InterruptedException {
        return processor.processConcurrently(files, this::countValidRecords, executor);
    }

    public Integer countValidRecords(Path path) throws Exception {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("File is empty: " + path);
        }
        if (!EXPECTED_HEADER.equals(lines.get(0).trim())) {
            throw new IOException("Invalid header in file: " + path);
        }

        int validRecords = 0;
        for (int lineIndex = 1; lineIndex < lines.size(); lineIndex++) {
            String line = lines.get(lineIndex);
            if (line.trim().isEmpty()) {
                continue;
            }
            if (isValidRecord(line)) {
                validRecords++;
            }
        }
        return validRecords;
    }

    private boolean isValidRecord(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            return false;
        }
        for (String field : fields) {
            if (field.trim().isEmpty()) {
                return false;
            }
        }
        try {
            Integer.parseInt(fields[3].trim());
        } catch (NumberFormatException error) {
            return false;
        }
        return VALID_STATUSES.contains(fields[4].trim());
    }
}

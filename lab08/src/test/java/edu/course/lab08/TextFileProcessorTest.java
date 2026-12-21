package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextFileProcessorTest {
    @TempDir
    Path tempDir;

    private final TextFileProcessor processor = new TextFileProcessor();

    @Test
    void sequentialCountsValidRecordsAndReportsInvalidFile() throws Exception {
        Path valid = createFile("valid.txt",
                "id;title;category;estimatedHours;status",
                "T-1;Task;backend;8;READY",
                "T-2;Bad row;frontend",
                "T-3;Task 2;frontend;3;DONE");
        Path empty = tempDir.resolve("empty.txt");
        Files.write(empty, List.of(), StandardCharsets.UTF_8);

        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(valid, empty));

        assertEquals(2, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(2, results.get(0).value());
        assertFalse(results.get(1).isSuccess());
    }

    @Test
    void concurrentProcessesFilesInInputOrderAndKeepsPartialErrors() throws Exception {
        Path valid = createFile("valid.txt",
                "id;title;category;estimatedHours;status",
                "T-1;Task;backend;8;READY");
        Path missing = tempDir.resolve("missing.txt");
        Path secondValid = createFile("second.txt",
                "id;title;category;estimatedHours;status",
                "T-2;Task;frontend;5;CREATED",
                "T-3;Task;frontend;abc;DONE");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(valid, missing, secondValid), executor);

            assertEquals(List.of(0, 1, 2),
                    results.stream().map(TaskResult::index).toList());
            assertTrue(results.get(0).isSuccess());
            assertEquals(1, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(2).isSuccess());
            assertEquals(1, results.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void invalidHeaderIsReportedAsFileError() throws Exception {
        Path invalid = createFile("invalid-header.txt", "wrong;header");

        TaskResult<Integer> result =
                processor.processSequentially(List.of(invalid)).get(0);

        assertFalse(result.isSuccess());
    }

    private Path createFile(String fileName, String... lines) throws Exception {
        Path path = tempDir.resolve(fileName);
        Files.write(path, List.of(lines), StandardCharsets.UTF_8);
        return path;
    }
}

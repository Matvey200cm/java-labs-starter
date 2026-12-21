package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void preparatoryCallablesUseFixedExecutor() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> first = () -> 10;
            Callable<Integer> second = () -> 20;
            Callable<Integer> third = () -> 30;

            List<Future<Integer>> futures = List.of(
                    executor.submit(first),
                    executor.submit(second),
                    executor.submit(third));

            List<Integer> values = new ArrayList<>();
            for (Future<Integer> future : futures) {
                values.add(future.get());
            }
            assertEquals(List.of(10, 20, 30), values);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void sequentialEmptyInputReturnsEmptyList() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(), input -> input * 2);

        assertTrue(results.isEmpty());
    }

    @Test
    void sequentialReturnsResultsAndPartialErrors() {
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(1, 2, 3),
                input -> {
                    if (input == 2) {
                        throw new IllegalArgumentException("bad input");
                    }
                    return input * 10;
                });

        assertEquals(List.of(10, 20, 30).size(), results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(10, results.get(0).value());
        assertEquals(1, results.get(1).index());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertEquals(30, results.get(2).value());
    }

    @Test
    void concurrentEmptyInputReturnsEmptyList() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(
                    List.of(), input -> input * 2, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentPreservesInputOrderAndPartialErrors() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<Integer> inputs = List.of(1, 2, 3);
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    inputs,
                    input -> {
                        if (input == 2) {
                            throw new IllegalArgumentException("bad input");
                        }
                        if (input == 1) {
                            TimeUnit.MILLISECONDS.sleep(40);
                        } else if (input == 3) {
                            TimeUnit.MILLISECONDS.sleep(5);
                        }
                        return input * 10;
                    },
                    executor);

            assertEquals(List.of(0, 1, 2),
                    results.stream().map(TaskResult::index).toList());
            assertEquals(10, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
            assertEquals(30, results.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void inputListIsNotModified() throws InterruptedException {
        List<Integer> inputs = new ArrayList<>(List.of(3, 1, 2));
        List<Integer> snapshot = new ArrayList<>(inputs);

        processor.processSequentially(inputs, input -> input);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(inputs, input -> input, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(snapshot, inputs);
    }

    @Test
    void ownerShutsDownExecutor() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        processor.processConcurrently(List.of(1, 2), input -> input, executor);

        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        assertTrue(executor.isShutdown());
    }
}

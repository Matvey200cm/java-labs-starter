package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            try {
                R value = function.apply(inputs.get(index));
                results.add(TaskResult.success(index, value));
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            T input = inputs.get(index);
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        try {
            for (int index = 0; index < futures.size(); index++) {
                try {
                    R value = futures.get(index).get();
                    results.add(TaskResult.success(index, value));
                } catch (ExecutionException error) {
                    Throwable cause = error.getCause();
                    Exception taskError = cause instanceof Exception
                            ? (Exception) cause
                            : new RuntimeException(cause);
                    results.add(TaskResult.failure(index, taskError));
                } catch (CancellationException error) {
                    results.add(TaskResult.failure(index, error));
                }
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            for (Future<R> future : futures) {
                future.cancel(true);
            }
            throw error;
        }
        return results;
    }
}

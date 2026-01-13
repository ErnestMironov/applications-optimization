package com.performance.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class PerformanceService {

    private static final int THREAD_POOL_SIZE = 10;
    private static final int TASK_COUNT = 100;
    private static final int COMPUTATION_COMPLEXITY = 10000; // For CPU-intensive task

    /**
     * Processes workload using traditional threads (ThreadPoolExecutor)
     * @return Result message with execution details
     */
    public String processWithTraditionalThreads() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                THREAD_POOL_SIZE,
                THREAD_POOL_SIZE,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>()
        );
        
        try (executor) {
            long startTime = System.currentTimeMillis();
            CountDownLatch latch = new CountDownLatch(TASK_COUNT);
            
            for (int i = 0; i < TASK_COUNT; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    try {
                        performLongOperation(taskId);
                    } finally {
                        latch.countDown();
                    }
                });
            }
            
            // Wait for all tasks to complete
            latch.await(60, TimeUnit.SECONDS);
            
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            executor.shutdown();
            boolean finished = executor.awaitTermination(5, TimeUnit.SECONDS);
            
            return String.format("Traditional threads completed %d tasks in %d ms (finished: %s)", 
                    TASK_COUNT, duration, finished);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Traditional threads execution was interrupted: " + e.getMessage();
        }
    }

    /**
     * Processes workload using virtual threads (Thread.ofVirtual())
     * @return Result message with execution details
     */
    public String processWithVirtualThreads() {
        long startTime = System.currentTimeMillis();
        CountDownLatch latch = new CountDownLatch(TASK_COUNT);
        
        try {
            Thread[] threads = new Thread[TASK_COUNT];
            
            // Create virtual threads
            for (int i = 0; i < TASK_COUNT; i++) {
                final int taskId = i;
                threads[i] = Thread.ofVirtual().start(() -> {
                    try {
                        performLongOperation(taskId);
                    } finally {
                        latch.countDown();
                    }
                });
            }
            
            // Wait for all threads to complete
            latch.await(60, TimeUnit.SECONDS);
            
            // Also join threads to ensure completion
            for (Thread thread : threads) {
                thread.join();
            }
            
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            return String.format("Virtual threads completed %d tasks in %d ms", 
                    TASK_COUNT, duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Virtual threads execution was interrupted: " + e.getMessage();
        }
    }

    /**
     * Performs a CPU-intensive operation (simulates long-running task)
     * @param taskId Task identifier for logging/debugging
     */
    private void performLongOperation(int taskId) {
        // CPU-intensive computation: calculate sum of squares
        long result = 0;
        for (int i = 0; i < COMPUTATION_COMPLEXITY; i++) {
            result += i * i;
        }
        
        // Additional computation to increase load
        double value = Math.sqrt(result);
        for (int i = 0; i < 1000; i++) {
            value = Math.sin(value) + Math.cos(value);
        }
    }
}

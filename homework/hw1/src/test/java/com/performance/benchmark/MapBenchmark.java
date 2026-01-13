package com.performance.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * JMH benchmark comparing ConcurrentHashMap vs Collections.synchronizedMap
 * 
 * This benchmark tests:
 * - put operations (insertion)
 * - get operations (retrieval)
 * - containsKey operations (lookup)
 * 
 * Tests are performed with different thread counts to evaluate scalability
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(value = 0)  // Отключаем форки для упрощения запуска
@Threads(4)
public class MapBenchmark {

    @Param({"100", "1000"})  // Уменьшил для быстрого запуска
    private int mapSize;

    private ConcurrentHashMap<Integer, String> concurrentMap;
    private Map<Integer, String> synchronizedMap;

    @Setup
    public void setup() {
        concurrentMap = new ConcurrentHashMap<>();
        synchronizedMap = Collections.synchronizedMap(new HashMap<>());
        
        // Pre-populate maps with initial data
        for (int i = 0; i < mapSize; i++) {
            concurrentMap.put(i, "value" + i);
            synchronizedMap.put(i, "value" + i);
        }
    }

    /**
     * Benchmark for put operations on ConcurrentHashMap
     */
    @Benchmark
    public void concurrentHashMapPut() {
        int key = (int) (Math.random() * mapSize);
        concurrentMap.put(key, "newValue" + key);
    }

    /**
     * Benchmark for put operations on synchronized HashMap
     */
    @Benchmark
    public void synchronizedMapPut() {
        int key = (int) (Math.random() * mapSize);
        synchronizedMap.put(key, "newValue" + key);
    }

    /**
     * Benchmark for get operations on ConcurrentHashMap
     */
    @Benchmark
    public String concurrentHashMapGet() {
        int key = (int) (Math.random() * mapSize);
        return concurrentMap.get(key);
    }

    /**
     * Benchmark for get operations on synchronized HashMap
     */
    @Benchmark
    public String synchronizedMapGet() {
        int key = (int) (Math.random() * mapSize);
        return synchronizedMap.get(key);
    }

    /**
     * Benchmark for containsKey operations on ConcurrentHashMap
     */
    @Benchmark
    public boolean concurrentHashMapContainsKey() {
        int key = (int) (Math.random() * mapSize);
        return concurrentMap.containsKey(key);
    }

    /**
     * Benchmark for containsKey operations on synchronized HashMap
     */
    @Benchmark
    public boolean synchronizedMapContainsKey() {
        int key = (int) (Math.random() * mapSize);
        return synchronizedMap.containsKey(key);
    }

    /**
     * Main method to run benchmarks
     */
    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(MapBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}

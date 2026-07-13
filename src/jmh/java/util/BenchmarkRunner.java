package util;

import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

public final class BenchmarkRunner {
    private BenchmarkRunner() {}

    public static void run(Class<?> benchmarkClass) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(benchmarkClass.getSimpleName())
                .warmupIterations(5)
                .measurementIterations(5)
                .forks(2)
                .build();
        new Runner(opt).run();
    }
}
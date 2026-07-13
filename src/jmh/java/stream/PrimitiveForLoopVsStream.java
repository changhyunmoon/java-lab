package stream;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 실험: Primitive Type(int) 데이터에서 for-loop vs 순차 스트림 vs 병렬 스트림 성능 비교
 *
 * 가설
 *  H1. 단순 연산에서는 for-loop이 가장 빠르다.
 *  H2. 연산이 무거워질수록 for-loop과 순차 스트림의 격차가 줄어든다.
 *  H3. 데이터가 크고 연산도 무거울 때만 병렬 스트림이 우위를 갖는다.
 *  H4. 데이터가 작을 때 병렬 스트림은 분할 오버헤드 때문에 가장 느리다.
 *
 * 실행: ./gradlew jmh
 * 결과: build/reports/jmh/results.csv
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class PrimitiveForLoopVsStream {

    // 데이터 크기를 바꿔가며 자동으로 모든 조합을 측정해준다.
    @Param({"100", "1000", "10000", "100000", "1000000"})
    private int size;

    private int[] data;

    @Setup(Level.Trial)
    public void setup() {
        // 시드 고정 -> 실행할 때마다 동일한 데이터로 재현 가능하게 함
        Random random = new Random(42);
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = random.nextInt(1_000_000);
        }
    }

    // ============================================================
    // 케이스 A. 단순 연산: 최댓값 찾기 (원소당 계산 비용이 매우 낮음)
    // ============================================================

    @Benchmark
    public int forLoop_simple() {
        int max = Integer.MIN_VALUE;
        for (int v : data) {
            if (v > max) {
                max = v;
            }
        }
        return max;
    }

    @Benchmark
    public int sequentialStream_simple() {
        return Arrays.stream(data)
                .max()
                .orElse(Integer.MIN_VALUE);
    }

    @Benchmark
    public int parallelStream_simple() {
        return Arrays.stream(data)
                .parallel()
                .max()
                .orElse(Integer.MIN_VALUE);
    }

    // ============================================================
    // 케이스 B. 무거운 연산: 소수 개수 세기 (원소당 계산 비용을 인위적으로 높임)
    // ============================================================

    @Benchmark
    public long forLoop_heavy() {
        long count = 0;
        for (int v : data) {
            if (isPrime(v)) {
                count++;
            }
        }
        return count;
    }

    @Benchmark
    public long sequentialStream_heavy() {
        return Arrays.stream(data)
                .filter(this::isPrime)
                .count();
    }

    @Benchmark
    public long parallelStream_heavy() {
        return Arrays.stream(data)
                .parallel()
                .filter(this::isPrime)
                .count();
    }

    private boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

}
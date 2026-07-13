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
 * 실험: Wrapper Type(Integer) 데이터에서 for-loop vs 순차 스트림 vs 병렬 스트림 성능 비교
 * PrimitiveForLoopVsStream과 동일한 구조 + 동일한 데이터 크기/시드로,
 * "타입만 primitive -> wrapper로 바뀌었을 때" 격차가 어떻게 달라지는지 비교하기 위한 실험.
 *
 * 가설
 *  H2 검증. Wrapper는 간접 참조(오토박싱) 비용 때문에,
 *           Primitive 실험 대비 for-loop과 순차 스트림의 격차가 줄어들 것이다.
 *
 * 실행: ./gradlew jmhJar 후 java -jar build/libs/java-lab-1.0.0-jmh.jar WrapperForLoopVsStream
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class WrapperForLoopVsStream {

    // Primitive 실험과 동일한 크기 단계로 맞춰서 직접 비교 가능하게 함
    @Param({"100", "1000", "10000", "100000", "1000000"})
    private int size;

    private Integer[] data;

    @Setup(Level.Trial)
    public void setup() {
        // 시드 고정 -> Primitive 실험과 같은 값 분포로 재현 가능하게 함
        Random random = new Random(42);
        data = new Integer[size];
        for (int i = 0; i < size; i++) {
            data[i] = random.nextInt(1_000_000);
        }
    }

    // ============================================================
    // 케이스 A. 단순 연산: 최댓값 찾기
    // ============================================================

    @Benchmark
    public Integer forLoop_simple() {
        Integer max = Integer.MIN_VALUE;
        for (Integer v : data) {
            if (v > max) {
                max = v;
            }
        }
        return max;
    }

    @Benchmark
    public Integer sequentialStream_simple() {
        return Arrays.stream(data).max(Integer::compareTo).orElse(Integer.MIN_VALUE);
    }

    @Benchmark
    public Integer parallelStream_simple() {
        return Arrays.stream(data).parallel().max(Integer::compareTo).orElse(Integer.MIN_VALUE);
    }

    // ============================================================
    // 케이스 B. 무거운 연산: 소수 개수 세기
    // ============================================================

    @Benchmark
    public long forLoop_heavy() {
        long count = 0;
        for (Integer v : data) {
            if (isPrime(v)) {
                count++;
            }
        }
        return count;
    }

    @Benchmark
    public long sequentialStream_heavy() {
        return Arrays.stream(data).filter(this::isPrime).count();
    }

    @Benchmark
    public long parallelStream_heavy() {
        return Arrays.stream(data).parallel().filter(this::isPrime).count();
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
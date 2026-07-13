# stream

`for-loop`과 `Stream API`(순차/병렬)의 성능 차이를 검증하는 벤치마크 모음입니다. "stream이 for-loop보다 느리다"는 통설이 실제로 어느 조건에서 성립하는지를, 데이터 타입(Primitive/Wrapper)과 연산 무게(단순/무거움)라는 두 축으로 나눠 확인합니다.

## 포함된 벤치마크

| 파일 | 비교 대상 | 데이터 타입 |
| --- | --- | --- |
| `PrimitiveForLoopVsStream.java` | for-loop / 순차 스트림 / 병렬 스트림 | `int[]` (Primitive Type) |
| `WrapperForLoopVsStream.java` | for-loop / 순차 스트림 / 병렬 스트림 | `Integer[]` (Wrapper Type) |

두 파일 모두 동일한 데이터 크기(100 / 1,000 / 10,000 / 100,000 / 1,000,000)와 동일한 시드로 값을 생성해, 순수하게 "타입"과 "순회 방식"만 다르게 비교할 수 있도록 설계했습니다.

각 파일은 연산 무게를 두 가지로 나눠 측정합니다.

- **단순 연산**: 최댓값 찾기 — 원소당 계산 비용이 매우 낮은 경우
- **무거운 연산**: 소수 개수 세기 — 원소당 계산 비용을 인위적으로 높인 경우

## 확인하려는 것

- for-loop이 순차 스트림보다 항상 빠른가, 아니면 조건에 따라 달라지는가
- 병렬 스트림이 손해를 보는 지점과 이득을 보는 지점의 경계(손익분기점)는 어디인가
- Primitive Type과 Wrapper Type의 차이가 이 손익분기점을 어떻게 바꾸는가

## 실행 방법

프로젝트 루트에서:

```bash
./gradlew jmhJar
java -jar build/libs/java-lab-1.0.0-jmh.jar PrimitiveForLoopVsStream
java -jar build/libs/java-lab-1.0.0-jmh.jar WrapperForLoopVsStream
```

## 결과 및 분석

가설, 실험 환경, 결과 표, 분석, 결론은 [`EXPERIMENTS.md`](../../../../EXPERIMENTS.md)의 "실험 1"과 "실험 2"에 정리되어 있습니다.

## 다음에 추가할 것

- 자료구조별 비교 (ArrayList vs LinkedList)
- stateful 연산(`distinct()` 등)에서의 병렬 스트림 오버헤드
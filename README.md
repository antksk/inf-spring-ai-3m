# 스프링 예제 모음

문제가 있는 코드와 고친 코드를 같은 조건에서 비교합니다.

JDK 26이 필요합니다. Gradle은 Wrapper가 받으며, Gradle 실행과 코드 컴파일, 시험 실행을 모두 Java 26으로 합니다. `./gradlew --version`의 `Launcher JVM` 줄이 26이 아니면 `JAVA_HOME`을 JDK 26으로 지정합니다. IDE를 사용한다면 Gradle JVM도 26으로 지정합니다.

```sh
export JAVA_HOME=<JDK 26 폴더>
```

2026-12-14에 확인한 공식 요구 사항: [Spring Boot 4.1.3](https://docs.spring.io/spring-boot/4.1/system-requirements.html)은 Java 17~27과 Gradle 8.14 이상 및 9.x를 지원합니다. [Gradle 9.9.4](https://docs.gradle.org/current/userguide/compatibility.html)는 Java 17~27에서 실행됩니다.

| 폴더 | 내용 |
|---|---|
| [missing-idempotency](missing-idempotency/) | 결제 요청 재전송과 멱등성 키 |
| [tx-external-call](tx-external-call/) | 외부 승인 대기와 데이터베이스 연결 |
| [n-plus-one](n-plus-one/) | 주문 목록의 추가 조회와 페치 조인 |
| [anemic-domain-model](anemic-domain-model/) | 취소 규칙의 누락과 공통 처리 |
| [verification-gate-preview](verification-gate-preview/) | 의존 규칙 검사 · 빌드 실패가 기대 결과 |

모든 명령은 저장소 루트에서 실행합니다. 각 편 README에 실행과 결과 비교 방법이 있습니다. 전체 시험은 `./gradlew test`, 전체 빌드는 `./gradlew build`로 실행합니다. 저장소 루트에서 편 이름 없이 전체 작업을 실행하면 의도적으로 실패하는 구조 검사 편은 건너뜁니다. 따라서 전체 실행의 `BUILD SUCCESSFUL`은 그 편의 시험 통과를 뜻하지 않습니다. 편 이름을 지정하거나 해당 편에서 실행하면 구조 검사도 실행됩니다.

결과 비교 명령의 `grep`, `diff`, `awk`는 macOS/Linux의 UTF-8 터미널 기준입니다. Windows에서는 `.\gradlew.bat :<편>:test`를 실행하고 출력과 해당 편의 `expected.txt`를 눈으로 비교합니다. Windows에서는 실행해 보지 않았습니다.

비교할 때 터미널에 `FAILURE`나 `BUILD FAILED`가 보이면 `diff` 출력이 비어 있어도 시험은 실패한 것입니다. 구조 검사 편은 의도적으로 빌드가 실패하는 예외이므로 위반 내용과 기록을 비교합니다.

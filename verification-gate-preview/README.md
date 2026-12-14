# 의존 규칙을 어기는 예제

**이 예제는 빌드 실패가 기대 결과입니다.** 주문 코드가 도메인에서 인프라를 참조하도록 일부러 작성해 구조 검사에 걸리게 합니다. 가짜 결제사는 외부 호출을 하지 않습니다.

JDK 26이 필요합니다(루트 README 참고). 저장소 루트에서 실행합니다.

```sh
./gradlew :verification-gate-preview:test
```

기록된 결과와 비교하려면 `./gradlew :verification-gate-preview:test 2>&1 | grep -oE '(Architecture Violation|Method <).*' | awk '!seen[$0]++' | diff - verification-gate-preview/expected.txt`를 실행합니다.

ArchUnit 1.5.1의 규칙은 `shop`에서 도메인 클래스가 인프라 클래스에 의존하는지 검사합니다. 2026-12-14 실행에서 승인 호출과 메서드 매개변수 타입이 각각 위반으로 나타났습니다. 시험 소스가 있는데 시험을 찾지 못하면 Gradle은 실패합니다. 저장소 루트에서 편 이름 없이 전체 작업을 실행하면 이 시험을 건너뜁니다. 루트에서 이 편을 지정하거나 편 폴더에서 실행하면 `test`, `check`, `build`에 포함됩니다.

복사본에서 직접 비교할 수 있습니다.

1. `Order.java`의 `pg.approve(amount);` 줄만 지우고 다시 실행합니다. 실행 결과는 매개변수 타입 위반 한 건이 남아 실패했습니다.
2. 이어서 `pay`의 매개변수에서 `PgClient` 타입도 없애고 다시 실행합니다. 실행 결과는 시험 한 개가 실행되어 통과했습니다. 규칙은 검사할 도메인 클래스가 없으면 기본 설정에서 실패합니다.

화면에 쓰는 코드는 [Order.java](src/main/java/shop/domain/Order.java#L1) 1~9행과 [ArchitectureTest.java](src/test/java/shop/ArchitectureTest.java#L10) 10~16행입니다.

이 검사는 지정한 패키지 사이의 의존만 확인합니다. 재전송 시 승인 횟수나 다른 패키지에 있는 외부 호출은 확인하지 않습니다.

ArchUnit 1.5.1은 2026-12-14에 [공식 배포 기록](https://github.com/TNG/ArchUnit/releases/tag/v1.5.1)과 [Maven Central](https://central.sonatype.com/artifact/com.tngtech.archunit/archunit-junit5/1.5.1)에서 확인했습니다. JUnit Platform Launcher 1.14.4는 ArchUnit의 [엔진 API 의존 버전](https://central.sonatype.com/artifact/com.tngtech.archunit/archunit-junit5-engine-api)에 맞췄습니다.

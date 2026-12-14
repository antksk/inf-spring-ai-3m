# 결제 요청 예제

같은 결제 요청의 재전송을 처리하는 두 가지 코드를 비교합니다. 외부 결제사는 사용하지 않습니다.

이 예제를 컴파일하려면 JDK 21~27과 Maven 3.6.3 이상이 필요합니다. 코드는 Java 21 기준으로 컴파일합니다. Spring Boot 4.1.3 자체의 Java 요구 사항은 17~27이며, 요구 사항은 2026-12-14에 [공식 문서](https://docs.spring.io/spring-boot/4.1/system-requirements.html)에서 확인했습니다.

| 폴더 | 내용 |
|---|---|
| [missing-idempotency](missing-idempotency/) | 결제 요청 재전송과 멱등성 키 |

`missing-idempotency` 폴더에서 `mvn -q test | grep '^\[결과\]'`를 실행합니다.

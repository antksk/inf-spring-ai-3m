# 스프링 예제 모음

문제가 있는 코드와 고친 코드를 같은 조건에서 비교합니다.

이 예제를 컴파일하려면 JDK 21~27과 Maven 3.6.3 이상이 필요합니다. 코드는 Java 21 기준으로 컴파일합니다. Spring Boot 4.1.3 자체의 Java 요구 사항은 17~27이며, 요구 사항은 2026-12-14에 [공식 문서](https://docs.spring.io/spring-boot/4.1/system-requirements.html)에서 확인했습니다.

| 폴더 | 내용 |
|---|---|
| [missing-idempotency](missing-idempotency/) | 결제 요청 재전송과 멱등성 키 |
| [tx-external-call](tx-external-call/) | 외부 승인 대기와 데이터베이스 연결 |
| [n-plus-one](n-plus-one/) | 주문 목록의 추가 조회와 페치 조인 |
| [anemic-domain-model](anemic-domain-model/) | 취소 규칙의 누락과 공통 처리 |
| [verification-gate-preview](verification-gate-preview/) | 의존 규칙 검사 · 빌드 실패가 기대 결과 |

편 폴더로 이동해 그 폴더 README의 명령을 실행합니다.

# 취소 규칙과 다섯 경로

주문 취소 규칙을 각 서비스에 둔 경우와 주문의 `cancel()`에 둔 경우를 비교합니다. 고객, 관리자, 자동 취소 배치, 환불, 제휴사 API를 HTTP 없이 직접 호출합니다. 주문은 H2 메모리 데이터베이스에 저장하고 처리 뒤 다시 읽습니다.

JDK 26이 필요합니다(루트 README 참고). 저장소 루트에서 실행합니다.

```sh
./gradlew :anemic-domain-model:test | grep -o '\[결과\].*'
```

기록된 결과와 비교하려면 `./gradlew :anemic-domain-model:test | grep -o '\[결과\].*' | diff - anemic-domain-model/expected.txt`를 실행합니다. 터미널에 `FAILURE`나 `BUILD FAILED`가 보이면 `diff`가 비어 있어도 시험은 실패입니다.

2026-12-14 실행 결과입니다. 각 시험은 새 주문으로 시작합니다. 변경 전에는 다섯 경로 모두 배송 중 취소를 거절하고 결제 완료 주문은 취소합니다. 변경 누락판 A도 이 기존 시험은 통과하지만, 상품 준비 중 주문은 관리자만 취소합니다. 공통 규칙판 B에서는 같은 상태의 다섯 경로가 모두 거절했습니다. B에서 JPQL 일괄 수정은 `Order.cancel()`을 거치지 않고 상품 준비 중 주문 한 행을 취소로 바꿨습니다.

각 결과에는 경로, 시작 상태, 응답과 저장된 상태가 나옵니다. 판마다 독립된 앱과 데이터베이스를 사용합니다.

화면에 쓰는 코드는 [변경 전 고객 서비스](src/main/java/example/before/OrderService.java#L14) 14~22행과 [공통 규칙판 주문](src/main/java/example/b/Order.java#L17) 17~22행입니다. [변경 누락판 관리자 서비스](src/main/java/example/a/AdminService.java)에는 준비 중 거절 조건이 빠져 있습니다.

이 예제는 실제 결제 취소나 환불, 동시 요청의 충돌, 객체를 거치지 않는 모든 데이터 변경 경로를 검증하지 않습니다.

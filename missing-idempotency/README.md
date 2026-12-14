# 같은 결제 요청 다시 보내기

가짜 결제사를 사용해 재전송할 때 승인과 저장이 몇 번 일어나는지 확인합니다. 실제 결제나 외부 호출은 없습니다. JDK 26이 필요합니다(루트 README 참고).

저장소 루트에서 실행합니다.

```sh
./gradlew :missing-idempotency:test | grep -o '\[결과\].*'
```

기록된 결과와 비교하려면 `./gradlew :missing-idempotency:test | grep -o '\[결과\].*' | diff - missing-idempotency/expected.txt`를 실행합니다. 터미널에 `FAILURE`나 `BUILD FAILED`가 보이면 `diff`가 비어 있어도 시험은 실패입니다.

시험은 실제 HTTP 요청을 보내며, 재전송할 때 첫 응답을 받고 버려 응답 유실을 흉내 냅니다. 승인 로그와 횟수, 저장된 결제 기록 수, HTTP 상태와 응답 거래 번호를 출력합니다.

- 한 번 보내면 A와 B 모두 승인과 기록이 한 번입니다.
- A는 같은 요청을 다시 보내면 두 번 승인하고 기록합니다.
- B는 같은 키를 다시 보내면 처음 거래 번호를 돌려주고 승인과 기록은 한 번입니다.
- B가 처리 중일 때 같은 키가 오면 `409 PROCESSING`을 돌려줍니다.
- B에 같은 주문을 새 키로 보내면 다시 승인합니다.

화면에 쓰는 코드는 [코드 A](src/main/java/example/PaymentA.java#L18) 18~26행과 [코드 B](src/main/java/example/PaymentB.java#L35) 35~42행입니다.

승인 뒤에 결제 기록 저장이 실패했을 때의 복구와 결제사 쪽 중복 방지는 확인하지 않습니다.

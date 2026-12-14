// 일부러 틀린 코드: 같은 요청을 다시 승인한다.
package example;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("a")
class PaymentA {
    private final FakePg pgClient;
    private final Payments payments;

    PaymentA(FakePg pgClient, Payments payments) {
        this.pgClient = pgClient;
        this.payments = payments;
    }

    @PostMapping("/payments")
    public PaymentResponse pay(
            @RequestBody PaymentRequest req) {
        PgResult pg = pgClient.approve(
                req.orderId(), req.amount());
        payments.save(Payment.approved(
                req.orderId(), pg.txId()));
        return PaymentResponse.ok(pg.txId());
    }
}

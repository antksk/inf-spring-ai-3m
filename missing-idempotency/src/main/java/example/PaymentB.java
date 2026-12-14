package example;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("b")
class PaymentBController {
    private final PaymentB service;
    PaymentBController(PaymentB service) { this.service = service; }
    @ExceptionHandler(PaymentProcessingException.class)
    ResponseEntity<String> processing() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("PROCESSING");
    }
    @PostMapping("/payments")
    PaymentResponse pay(@RequestHeader("Idempotency-Key") String key,
                        @RequestBody PaymentRequest request) {
        return service.pay(key, request);
    }
}

@Service
@Profile("b")
class PaymentB {
    private final KeyTransactions keys;
    private final FakePg pgClient;
    PaymentB(KeyTransactions keys, FakePg pgClient) {
        this.keys = keys;
        this.pgClient = pgClient;
    }

    public PaymentResponse pay(
            String key,
            PaymentRequest request) {
        if (!reserve(key)) {
            return previous(key);
        }
        return charge(key, request);
    }

    private boolean reserve(String key) { return keys.reserve(key); }
    private PaymentResponse previous(String key) { return keys.previous(key); }
    private PaymentResponse charge(String key, PaymentRequest request) {
        PgResult pg = pgClient.approve(request.orderId(), request.amount());
        keys.complete(key, request.orderId(), pg.txId());
        return PaymentResponse.ok(pg.txId());
    }
}

class PaymentProcessingException extends RuntimeException {}

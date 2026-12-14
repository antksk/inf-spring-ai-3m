package example;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;

record PaymentRequest(long orderId, int amount) {}
record PaymentResponse(String txId) {
    static PaymentResponse ok(String txId) { return new PaymentResponse(txId); }
}
record PgResult(String txId) {}

@Entity
class Payment {
    @Id @GeneratedValue Long id;
    long orderId;
    String txId;
    protected Payment() {}
    static Payment approved(long orderId, String txId) {
        Payment payment = new Payment();
        payment.orderId = orderId;
        payment.txId = txId;
        return payment;
    }
}
interface Payments extends JpaRepository<Payment, Long> {}

@Entity
class PaymentKey {
    @Id String id;
    String txId;
    protected PaymentKey() {}
    PaymentKey(String id) { this.id = id; }
}

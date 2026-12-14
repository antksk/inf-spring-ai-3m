package example;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
class FakePg {
    private final AtomicLong sequence = new AtomicLong();
    private volatile CountDownLatch entered = new CountDownLatch(1);
    void resetSignal() { entered = new CountDownLatch(1); }
    CountDownLatch entered() { return entered; }
    PgResult approve(int amount) {
        entered.countDown();
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        return new PgResult("PG-" + sequence.incrementAndGet());
    }
}

package example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

@Component
class FakePg {
    record Approval(long orderId, int amount, String txId) {}
    private final List<Approval> approvals = new ArrayList<>();
    private volatile CountDownLatch entered;
    private volatile CountDownLatch release;
    PgResult approve(long orderId, int amount) {
        CountDownLatch signal = entered;
        CountDownLatch gate = release;
        if (signal != null && gate != null) {
            signal.countDown();
            try {
                if (!gate.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("approval timed out");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(ex);
            }
        }
        synchronized (this) {
            String txId = "PG-%04d".formatted(approvals.size() + 1);
            approvals.add(new Approval(orderId, amount, txId));
            return new PgResult(txId);
        }
    }
    synchronized List<Approval> approvals() { return List.copyOf(approvals); }
    synchronized void reset() { approvals.clear(); entered = null; release = null; }
    void pause(CountDownLatch entered, CountDownLatch release) { this.entered = entered; this.release = release; }
}

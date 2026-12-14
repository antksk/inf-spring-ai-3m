package example.b;

import example.shared.CancelPath;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AutoCancelService implements CancelPath {
    private final OrderRepository orders;
    AutoCancelService(OrderRepository orders) { this.orders = orders; }
    public String name() { return "자동 취소 배치"; }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        order.cancel();
    }
}

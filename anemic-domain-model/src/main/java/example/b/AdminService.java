package example.b;

import example.shared.CancelPath;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AdminService implements CancelPath {
    private final OrderRepository orders;
    AdminService(OrderRepository orders) { this.orders = orders; }
    public String name() { return "관리자"; }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        order.cancel();
    }
}

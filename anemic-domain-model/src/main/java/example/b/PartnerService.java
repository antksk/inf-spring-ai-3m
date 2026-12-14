package example.b;

import example.shared.CancelPath;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PartnerService implements CancelPath {
    private final OrderRepository orders;
    PartnerService(OrderRepository orders) { this.orders = orders; }
    public String name() { return "제휴사 API"; }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        order.cancel();
    }
}

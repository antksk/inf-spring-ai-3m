package example.a;

import example.shared.CancelPath;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static example.shared.Status.*;

@Service
class RefundService implements CancelPath {
    private final OrderRepository orders;
    RefundService(OrderRepository orders) { this.orders = orders; }
    public String name() { return "환불"; }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        if (order.getStatus() == SHIPPING)
            throw new IllegalStateException("배송 중에는 취소할 수 없습니다");
        if (order.getStatus() == PREPARING)
            throw new IllegalStateException("상품 준비 중에는 취소할 수 없습니다");
        order.setStatus(CANCELED);
    }
}

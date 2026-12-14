// 일부러 준비 중 취소 조건을 빠뜨린 코드.
package example.a;

import example.shared.CancelPath;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static example.shared.Status.*;

@Service
class AdminService implements CancelPath {
    private final OrderRepository orders;
    AdminService(OrderRepository orders) { this.orders = orders; }
    public String name() { return "관리자"; }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        if (order.getStatus() == SHIPPING)
            throw new IllegalStateException("배송 중에는 취소할 수 없습니다");
        order.setStatus(CANCELED);
    }
}

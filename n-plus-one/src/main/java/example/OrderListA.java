// 일부러 문제가 있는 코드: 주문마다 상품을 따로 조회한다.
package example;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("a")
class OrderListA {
    private final OrderRepository orderRepository;
    OrderListA(OrderRepository orderRepository) { this.orderRepository = orderRepository; }

    @Transactional(readOnly = true)
    public List<OrderSummary> list() {
        List<Order> orders =
            orderRepository.findAll();
        return orders.stream()
            .map(o -> new OrderSummary(
                o.getId(),
                o.getOrderItems().size()))
            .toList();
    }
}

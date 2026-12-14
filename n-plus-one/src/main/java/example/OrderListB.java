package example;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("b")
class OrderListB {
    private final OrderRepository orderRepository;
    OrderListB(OrderRepository orderRepository) { this.orderRepository = orderRepository; }
    @Transactional(readOnly = true)
    public List<OrderSummary> list() {
        return orderRepository.findAllWithItems().stream()
                .map(o -> new OrderSummary(o.getId(), o.getOrderItems().size()))
                .toList();
    }
}

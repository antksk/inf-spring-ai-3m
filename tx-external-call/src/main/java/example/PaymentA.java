// 일부러 문제가 있는 코드: 외부 응답을 기다리는 동안 연결을 유지한다.
package example;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("a")
class PaymentA implements PaymentService {
    private final OrderRepository orderRepository;
    private final FakePg pgClient;
    PaymentA(OrderRepository orderRepository, FakePg pgClient) {
        this.orderRepository = orderRepository;
        this.pgClient = pgClient;
    }

    @Transactional
    public void pay(Long orderId) {
        Order order = orderRepository
            .findById(orderId)
            .orElseThrow();
        PgResult result = pgClient
            .approve(order.getAmount());
        order.markPaid(result.txId());
    }
}

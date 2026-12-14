package example;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("b")
class PaymentB implements PaymentService {
    private final OrderReader orderReader;
    private final OrderWriter orderWriter;
    private final FakePg pgClient;
    PaymentB(OrderReader orderReader, OrderWriter orderWriter, FakePg pgClient) {
        this.orderReader = orderReader;
        this.orderWriter = orderWriter;
        this.pgClient = pgClient;
    }

    public void pay(Long orderId) {
        Order order =
            orderReader.get(orderId);
        PgResult result = pgClient
            .approve(order.getAmount());
        orderWriter.markPaid(
            orderId, result.txId());
    }
}

@Service
class OrderReader {
    private final OrderRepository orders;
    OrderReader(OrderRepository orders) { this.orders = orders; }
    @Transactional(readOnly = true)
    public Order get(Long id) { return orders.findById(id).orElseThrow(); }
}

@Service
class OrderWriter {
    private final OrderRepository orders;
    OrderWriter(OrderRepository orders) { this.orders = orders; }
    @Transactional
    public void markPaid(Long id, String txId) {
        orders.findById(id).orElseThrow().markPaid(txId);
    }
}

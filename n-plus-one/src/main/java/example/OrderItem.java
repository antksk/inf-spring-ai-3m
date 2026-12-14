package example;

import jakarta.persistence.*;

@Entity
@Table(indexes = @Index(name = "idx_order_item_order", columnList = "order_id"))
class OrderItem {
    @Id private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    protected OrderItem() {}
}

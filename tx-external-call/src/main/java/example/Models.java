package example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
@Table(name = "orders")
class Order {
    @Id Long id;
    int amount;
    String transactionId;
    protected Order() {}
    int getAmount() { return amount; }
    void markPaid(String txId) { transactionId = txId; }
}
interface OrderRepository extends JpaRepository<Order, Long> {}

@Entity
class Product {
    @Id Long id;
    String name;
    protected Product() {}
}
interface ProductRepository extends JpaRepository<Product, Long> {}
record PgResult(String txId) {}

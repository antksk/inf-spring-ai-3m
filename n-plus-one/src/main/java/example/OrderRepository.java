package example;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("select o from Order o " +
        "left join fetch o.orderItems")
    List<Order> findAllWithItems();
}

package example.b;

import jakarta.persistence.*;
import example.shared.Status;
import static example.shared.Status.*;
import org.springframework.util.Assert;

@Entity
@Table(name = "orders")
class Order {
    @Id private Long id;
    @Enumerated(EnumType.STRING)
    private Status status;
    protected Order() {}
    Status getStatus() { return status; }

    public void cancel() {
        Assert.state(status != SHIPPING
                && status != PREPARING,
                "취소할 수 없는 상태");
        status = CANCELED;
    }
}

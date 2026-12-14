package example.before;

import jakarta.persistence.*;
import example.shared.Status;
import static example.shared.Status.*;

@Entity
@Table(name = "orders")
class Order {
    @Id private Long id;
    @Enumerated(EnumType.STRING)
    private Status status;
    protected Order() {}
    Status getStatus() { return status; }
    void setStatus(Status status) { this.status = status; }
}

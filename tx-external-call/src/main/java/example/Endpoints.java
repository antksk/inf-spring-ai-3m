package example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

interface PaymentService { void pay(Long orderId); }

@RestController
class Endpoints {
    private final PaymentService payments;
    private final ProductRepository products;
    Endpoints(PaymentService payments, ProductRepository products) {
        this.payments = payments;
        this.products = products;
    }
    @PostMapping("/payments/{orderId}")
    void pay(@PathVariable Long orderId) { payments.pay(orderId); }
    @GetMapping("/products/{id}")
    String product(@PathVariable Long id) { return products.findById(id).orElseThrow().name; }
    @ExceptionHandler(Exception.class)
    ResponseEntity<String> error(Exception exception) {
        Throwable root = exception;
        while (root.getCause() != null && root.getCause() != root) root = root.getCause();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(root.getMessage() == null ? root.getClass().getName() : root.getMessage());
    }
}

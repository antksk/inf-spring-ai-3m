package example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"a", "b"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CEmptyOrderTest extends OrderTestSupport {
    @Autowired OrderListA a;
    @Autowired OrderListB b;
    @Test void emptyOrder() {
        seed(3, true);
        var stats = resetStatistics();
        var rowsA = a.list();
        check("시험3 A", stats, rowsA, 3, 3, 4, true);
        stats = resetStatistics();
        var rowsB = b.list();
        check("시험3 B", stats, rowsB, 3, 3, 1, true);
    }
}

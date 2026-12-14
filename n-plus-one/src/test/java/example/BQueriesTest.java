package example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("b")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BQueriesTest extends OrderTestSupport {
    @Autowired OrderListB service;
    @Test void hundredThousand() {
        seed(100000, false);
        var stats = resetStatistics();
        var rows = service.list();
        check("시험2 B 주문100000", stats, rows, 100000, 200000, 1, false);
    }
}

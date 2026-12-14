package example;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("a")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AQueriesTest extends OrderTestSupport {
    @Autowired OrderListA service;
    void measure(int count) {
        seed(count, false);
        var stats = resetStatistics();
        var rows = service.list();
        check("시험1 A 주문" + count, stats, rows, count, count * 2, count + 1L, false);
    }
    @Test @org.junit.jupiter.api.Order(1) void ten() { measure(10); }
    @Test @org.junit.jupiter.api.Order(2) void thousand() { measure(1000); }
    @Test @org.junit.jupiter.api.Order(3) void hundredThousand() { measure(100000); }
}

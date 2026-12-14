package example;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("a")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AHttpTest extends HttpTestSupport {
    @BeforeEach void before() { reset(); }
    @Test @Order(1) void single() throws Exception {
        var r = send(null);
        report("시험1 A", r);
        assertEquals(200, r.statusCode());
        assertEquals("PG-0001", tx(r));
        assertEquals(1, pg.approvals().size());
        assertEquals(1, count());
    }
    @Test @Order(2) void resend() throws Exception {
        // 첫 응답을 받고 버린다. 거래 번호는 비교를 위해 보관한다.
        var first = send(null);
        var second = send(null);
        report("시험2 A", first, second);
        assertEquals(200, first.statusCode());
        assertEquals(200, second.statusCode());
        assertNotEquals(tx(first), tx(second));
        assertEquals(2, pg.approvals().size());
        assertEquals(2, count());
    }
}

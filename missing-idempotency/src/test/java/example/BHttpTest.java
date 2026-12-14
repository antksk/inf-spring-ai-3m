package example;

import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("b")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BHttpTest extends HttpTestSupport {
    @BeforeEach void before() { reset(); }
    @Test @Order(1) void single() throws Exception {
        var r = send("key1");
        report("시험1 B", r);
        assertEquals(200, r.statusCode());
        assertEquals("PG-0001", tx(r));
        assertEquals(1, pg.approvals().size());
        assertEquals(1, count());
    }
    @Test @Order(2) void resend() throws Exception {
        // 첫 응답을 받고 버린다. 거래 번호는 비교를 위해 보관한다.
        var first = send("key1");
        var second = send("key1");
        report("시험3 B", first, second);
        assertEquals(200, first.statusCode());
        assertEquals(200, second.statusCode());
        assertEquals("PG-0001", tx(first));
        assertEquals(tx(first), tx(second));
        assertEquals(1, pg.approvals().size());
        assertEquals(1, count());
    }
    @Test @Order(3) void simultaneous() throws Exception {
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        pg.pause(entered, release);
        var executor = Executors.newSingleThreadExecutor();
        try {
            var first = executor.submit(() -> send("key1"));
            assertTrue(entered.await(5, TimeUnit.SECONDS));
            int approvalsWhilePaused = pg.approvals().size();
            var second = send("key1");
            assertEquals(409, second.statusCode());
            assertEquals("PROCESSING", second.body());
            assertEquals(0, approvalsWhilePaused);
            release.countDown();
            var result = first.get(10, TimeUnit.SECONDS);
            report("시험4 B 처리중승인횟수=" + approvalsWhilePaused
                    + " 409본문=" + second.body(), result, second);
            assertEquals(200, result.statusCode());
            assertEquals("PG-0001", tx(result));
            assertEquals(1, pg.approvals().size());
            assertEquals(1, count());
        } finally {
            release.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }
    @Test @Order(4) void newKey() throws Exception {
        var first = send("key1");
        var second = send("key2");
        report("시험5 B", first, second);
        assertEquals(200, first.statusCode());
        assertEquals(200, second.statusCode());
        assertNotEquals(tx(first), tx(second));
        assertEquals(2, pg.approvals().size());
        assertEquals(2, count());
    }
}

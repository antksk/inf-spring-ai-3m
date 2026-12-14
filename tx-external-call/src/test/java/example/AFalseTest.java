package example;

import java.util.List;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.jpa.open-in-view=false")
@ActiveProfiles("a")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AFalseTest extends LoadTestSupport {
    String label() { return "시험1 A/false"; }
    int expectedActiveConnections() { return 1; }
    void checkProducts(List<Result> results) {
        assertTrue(results.stream().anyMatch(r -> r.status() != 200
                && r.body().contains("Connection is not available")
                && r.body().contains("timed out")), "연결 대기 시간 초과 실패가 없다");
    }
}

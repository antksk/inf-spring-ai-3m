package example;

import java.util.List;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.jpa.open-in-view=false")
@ActiveProfiles("b")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BFalseTest extends LoadTestSupport {
    String label() { return "시험2 B/false"; }
    int expectedActiveConnections() { return 0; }
    void checkProducts(List<Result> results) {
        assertEquals(80, results.stream().filter(r -> r.status() == 200).count());
    }
}

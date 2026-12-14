package example;

import java.util.List;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.jpa.open-in-view=true")
@ActiveProfiles("b")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CTrueTest extends LoadTestSupport {
    String label() { return "시험3 B/true"; }
    int expectedActiveConnections() { return 1; }
    void checkProducts(List<Result> results) { }
}

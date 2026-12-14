package example;

import example.b.BulkCancel;
import example.shared.CancelPath;
import example.shared.Status;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import static example.shared.Status.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CancellationTest {
    private static final List<String> PATHS = List.of("고객", "관리자", "자동 취소 배치", "환불", "제휴사 API");
    private final AtomicLong ids = new AtomicLong();

    ConfigurableApplicationContext start(Class<?> application, String db) {
        return new SpringApplicationBuilder(application).web(WebApplicationType.NONE)
                .properties("spring.datasource.url=jdbc:h2:mem:" + db + ";DB_CLOSE_DELAY=-1")
                .run();
    }
    Long newOrder(JdbcTemplate jdbc, Status status) {
        long id = ids.incrementAndGet();
        jdbc.update("insert into orders (id, status) values (?, ?)", id, status.name());
        return id;
    }
    String saved(JdbcTemplate jdbc, long id) {
        return jdbc.queryForObject("select status from orders where id = ?", String.class, id);
    }
    CancelPath path(ConfigurableApplicationContext context, String name) {
        Map<String, CancelPath> beans = context.getBeansOfType(CancelPath.class);
        return beans.values().stream().filter(bean -> bean.name().equals(name)).findFirst().orElseThrow();
    }
    void runCase(ConfigurableApplicationContext context, String label, String name,
                 Status initial, boolean shouldReject) {
        JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
        long id = newOrder(jdbc, initial);
        String response;
        boolean rejected;
        try {
            path(context, name).cancel(id);
            response = "취소됨";
            rejected = false;
        } catch (IllegalStateException exception) {
            response = "거절(" + exception.getMessage() + ")";
            rejected = true;
        }
        String stored = saved(jdbc, id);
        System.out.println("[결과] " + label + " 경로=" + name + " 시작=" + initial
                + " 응답=" + response + " 저장=" + stored);
        assertEquals(shouldReject, rejected);
        assertEquals(shouldReject ? initial.name() : CANCELED.name(), stored);
    }
    // 세 판에 동일한 기존 조건과 다섯 경로를 적용한다.
    void existingCases(ConfigurableApplicationContext context, String label) {
        for (String name : PATHS) {
            runCase(context, label, name, SHIPPING, true);
            runCase(context, label, name, PAID, false);
        }
    }
    void preparingCases(ConfigurableApplicationContext context, String label, boolean adminAllowed) {
        for (String name : PATHS) {
            runCase(context, label, name, PREPARING, !(adminAllowed && name.equals("관리자")));
        }
    }
    @Test @Order(1) void beforeExisting() {
        try (var before = start(example.before.Application.class, "before")) {
            existingCases(before, "시험1 before");
        }
    }
    @Test @Order(2) void aExisting() {
        try (var a = start(example.a.Application.class, "a")) {
            existingCases(a, "시험2 a");
        }
    }
    @Test @Order(3) void aPreparing() {
        try (var a = start(example.a.Application.class, "a")) {
            preparingCases(a, "시험3 a", true);
        }
    }
    @Test @Order(4) void bExisting() {
        try (var b = start(example.b.Application.class, "b")) {
            existingCases(b, "기존시험 b");
        }
    }
    @Test @Order(5) void bPreparing() {
        try (var b = start(example.b.Application.class, "b")) {
            preparingCases(b, "시험4 b", false);
        }
    }
    @Test @Order(6) void bBulkUpdate() {
        try (var b = start(example.b.Application.class, "b")) {
            JdbcTemplate jdbc = b.getBean(JdbcTemplate.class);
            long id = newOrder(jdbc, PREPARING);
            int changed = b.getBean(BulkCancel.class).cancel(id);
            String stored = saved(jdbc, id);
            System.out.println("[결과] 시험5 b 경로=JPQL일괄수정 시작=" + PREPARING
                    + " 응답=" + (changed > 0 ? "변경됨" : "변경없음")
                    + " 변경행=" + changed + " 저장=" + stored);
            assertEquals(1, changed);
            assertEquals(CANCELED.name(), stored);
        }
    }
}

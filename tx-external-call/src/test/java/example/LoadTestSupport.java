package example;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;

abstract class LoadTestSupport {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    @Autowired HikariDataSource dataSource;
    @Autowired FakePg pg;
    final HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10)).build();
    abstract String label();
    abstract int expectedActiveConnections();
    abstract void checkProducts(List<Result> results);

    record Result(int status, String body, long elapsedMs) {}
    record Sample(int active, int waiting) {}

    @BeforeEach void setup() {
        db.update("delete from orders");
        db.update("delete from product");
        db.update("insert into product (id, name) values (1, 'coffee')");
        db.batchUpdate("insert into orders (id, amount) values (?, ?)",
                java.util.stream.LongStream.rangeClosed(1, 801).boxed().toList(), 200,
                (ps, id) -> { ps.setLong(1, id); ps.setInt(2, 2400); });
    }
    CompletableFuture<Result> send(String path, boolean payment) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofMinutes(5));
        if (payment) request.POST(HttpRequest.BodyPublishers.noBody()); else request.GET();
        long start = System.nanoTime();
        return client.sendAsync(request.build(), HttpResponse.BodyHandlers.ofString())
                .handle((response, failure) -> new Result(failure == null ? response.statusCode() : 0,
                        failure == null ? response.body() : failure.toString(),
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)));
    }
    @Test void singleAndLoad() throws Exception {
        pg.resetSignal();
        CompletableFuture<Result> one = send("/payments/801", true);
        try {
            assertTrue(pg.entered().await(10, TimeUnit.SECONDS), "승인 진입 시간 초과");
            int active = dataSource.getHikariPoolMXBean().getActiveConnections();
            System.out.println("[결과] " + label() + " 승인대기중사용연결=" + active);
            assertEquals(expectedActiveConnections(), active);
        } finally {
            assertEquals(200, one.get(20, TimeUnit.SECONDS).status());
        }
        runLoad();
    }
    void runLoad() throws Exception {
        List<CompletableFuture<Result>> payments = new ArrayList<>();
        List<CompletableFuture<Result>> products = new ArrayList<>();
        List<Sample> samples = Collections.synchronizedList(new ArrayList<>());
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();
        long start = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
        try {
            for (int i = 0; i < 800; i++) {
                int id = i + 1;
                payments.add(schedule(scheduler, start, i * 50L, "/payments/" + id, true));
            }
            for (int i = 0; i < 40; i++) {
                products.add(schedule(scheduler, start, i * 1000L + 250, "/products/1", false));
                products.add(schedule(scheduler, start, i * 1000L + 750, "/products/1", false));
            }
            for (int i = 0; i < 400; i++) {
                long due = start + TimeUnit.MILLISECONDS.toNanos(i * 100L);
                scheduler.schedule(() -> samples.add(new Sample(pool.getActiveConnections(),
                                pool.getThreadsAwaitingConnection())),
                        Math.max(0, due - System.nanoTime()), TimeUnit.NANOSECONDS);
            }
            List<CompletableFuture<Result>> all = new ArrayList<>(payments);
            all.addAll(products);
            CompletableFuture.allOf(all.toArray(CompletableFuture[]::new)).get(6, TimeUnit.MINUTES);
            List<Result> payResults = payments.stream().map(CompletableFuture::join).toList();
            List<Result> productResults = products.stream().map(CompletableFuture::join).toList();
            report(payResults, productResults, samples);
            assertEquals(800, payResults.size());
            assertEquals(80, productResults.size());
            checkProducts(productResults);
        } finally {
            scheduler.shutdownNow();
            assertTrue(scheduler.awaitTermination(10, TimeUnit.SECONDS));
        }
    }
    CompletableFuture<Result> schedule(ScheduledExecutorService scheduler, long start, long offsetMs,
                                       String path, boolean payment) {
        CompletableFuture<Result> result = new CompletableFuture<>();
        long due = start + TimeUnit.MILLISECONDS.toNanos(offsetMs);
        scheduler.schedule(() -> {
            try {
                send(path, payment).whenComplete((value, failure) -> {
                    if (failure != null) result.completeExceptionally(failure);
                    else result.complete(value);
                });
            } catch (Exception failure) { result.completeExceptionally(failure); }
        }, Math.max(0, due - System.nanoTime()), TimeUnit.NANOSECONDS);
        return result;
    }
    static String stats(List<Long> values) {
        if (values.isEmpty()) return "없음";
        List<Long> sorted = values.stream().sorted().toList();
        int n = sorted.size();
        double median = n % 2 == 1 ? sorted.get(n / 2) : (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
        return "최소=" + sorted.get(0) + " 중앙값=" + median + " 최대=" + sorted.get(n - 1);
    }
    void report(List<Result> payments, List<Result> products, List<Sample> samples) {
        long success = products.stream().filter(r -> r.status() == 200).count();
        Map<Integer, Long> failures = new TreeMap<>();
        products.stream().filter(r -> r.status() != 200).forEach(r -> failures.merge(r.status(), 1L, Long::sum));
        var pattern = Pattern.compile("(?i)(?:timed out after|after)\\s+(\\d+)\\s*ms");
        List<Long> timeouts = new ArrayList<>();
        String example = "없음";
        for (Result r : products) {
            if (r.status() == 200) continue;
            var matcher = pattern.matcher(r.body());
            if (matcher.find()) {
                timeouts.add(Long.parseLong(matcher.group(1)));
                if (example.equals("없음")) example = r.body().replace('\n', ' ');
            }
        }
        List<Result> successfulProducts = products.stream().filter(r -> r.status() == 200).toList();
        long slowSuccesses = successfulProducts.stream().filter(r -> r.elapsedMs() > 30000).count();
        long paySuccess = payments.stream().filter(r -> r.status() == 200).count();
        System.out.println("[측정] " + label() + " 상품 성공=" + success + " 실패=" + (products.size() - success)
                + " 실패상태=" + failures + " 연결시간초과ms " + stats(timeouts) + " 오류예=" + example);
        System.out.println("[측정] " + label() + " 상품응답ms " + stats(products.stream().map(Result::elapsedMs).toList())
                + " 결제 성공=" + paySuccess + " 실패=" + (payments.size() - paySuccess));
        System.out.println("[측정] " + label() + " 성공상품응답ms "
                + stats(successfulProducts.stream().map(Result::elapsedMs).toList())
                + " 성공중30초초과=" + slowSuccesses);
        System.out.println("[측정] " + label() + " 표본=" + samples.size() + " 사용연결 "
                + stats(samples.stream().map(s -> (long) s.active()).toList()) + " 대기스레드 "
                + stats(samples.stream().map(s -> (long) s.waiting()).toList()));
    }
}

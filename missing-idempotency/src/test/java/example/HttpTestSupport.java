package example;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

abstract class HttpTestSupport {
    @LocalServerPort int port;
    @Autowired FakePg pg;
    @Autowired JdbcTemplate db;
    final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    void reset() {
        db.update("delete from payment");
        db.update("delete from payment_key");
        pg.reset();
    }
    HttpResponse<String> send(String key) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/payments"))
                .timeout(Duration.ofSeconds(10)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"orderId\":1,\"amount\":2400}"));
        if (key != null) request.header("Idempotency-Key", key);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
    String tx(HttpResponse<String> response) {
        var matcher = java.util.regex.Pattern.compile("PG-\\d{4}").matcher(response.body());
        return matcher.find() ? matcher.group() : "없음";
    }
    long count() { return db.queryForObject("select count(*) from payment", Long.class); }
    void report(String label, HttpResponse<String>... responses) {
        var details = java.util.Arrays.stream(responses)
                .map(r -> r.statusCode() + "/" + tx(r)).toList();
        System.out.println("[결과] " + label + " 승인로그=" + pg.approvals()
                + " 승인횟수=" + pg.approvals().size() + " 기록수=" + count() + " 응답=" + details);
    }
}

package example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;

abstract class OrderTestSupport {
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;
    @Autowired EntityManagerFactory entityManagerFactory;

    void seed(int count, boolean mixed) {
        jdbc.update("delete from order_item");
        jdbc.update("delete from orders");
        for (int first = 1; first <= count; first += 1000) {
            int start = first;
            int size = Math.min(1000, count - first + 1);
            jdbc.batchUpdate("insert into orders (id) values (?)", new BatchPreparedStatementSetter() {
                public int getBatchSize() { return size; }
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    ps.setLong(1, start + i);
                }
            });
        }
        int itemCount = mixed ? 3 : count * 2;
        for (int first = 1; first <= itemCount; first += 1000) {
            int start = first;
            int size = Math.min(1000, itemCount - first + 1);
            jdbc.batchUpdate("insert into order_item (id, order_id) values (?, ?)", new BatchPreparedStatementSetter() {
                public int getBatchSize() { return size; }
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    long id = start + i;
                    ps.setLong(1, id);
                    ps.setLong(2, mixed ? (id <= 2 ? 1 : 2) : (id + 1) / 2);
                }
            });
        }
    }
    Statistics resetStatistics() {
        entityManager.clear();
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        return stats;
    }
    void check(String label, Statistics stats, List<OrderSummary> rows, int orders, int items,
               long queries, boolean mixed) {
        long observedQueries = stats.getPrepareStatementCount();
        long distinct = rows.stream().map(OrderSummary::orderId).distinct().count();
        long totalItems = rows.stream().mapToLong(OrderSummary::itemCount).sum();
        Map<Long, Integer> perOrder = new TreeMap<>();
        if (mixed) rows.forEach(row -> perOrder.put(row.orderId(), row.itemCount()));
        System.out.println("[결과] " + label + " 쿼리=" + observedQueries + " 주문=" + rows.size()
                + " 서로다른주문=" + distinct + " 상품합계=" + totalItems
                + (mixed ? " 주문별상품=" + perOrder : ""));
        assertEquals(queries, observedQueries);
        assertEquals(orders, rows.size());
        assertEquals(orders, distinct);
        assertEquals(items, totalItems);
        if (mixed) assertEquals(Map.of(1L, 2, 2L, 1, 3L, 0), perOrder);
    }
}

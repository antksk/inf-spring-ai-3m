package example;

import jakarta.persistence.EntityManager;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class KeyTransactions {
    private final EntityManager em;
    private final TransactionTemplate transactions;
    private final Payments payments;
    private final JdbcTemplate jdbc;
    KeyTransactions(EntityManager em, TransactionTemplate transactions, Payments payments, JdbcTemplate jdbc) {
        this.em = em;
        this.transactions = transactions;
        this.payments = payments;
        this.jdbc = jdbc;
    }
    boolean reserve(String key) {
        try {
            transactions.executeWithoutResult(status -> {
                jdbc.update("insert into payment_key (id) values (?)", key);
            });
            return true;
        } catch (DuplicateKeyException ex) {
            return false;
        }
    }
    PaymentResponse previous(String key) {
        return transactions.execute(status -> {
            PaymentKey found = em.find(PaymentKey.class, key);
            if (found == null || found.txId == null) {
                throw new PaymentProcessingException();
            }
            return PaymentResponse.ok(found.txId);
        });
    }
    void complete(String key, long orderId, String txId) {
        transactions.executeWithoutResult(status -> {
            payments.save(Payment.approved(orderId, txId));
            em.find(PaymentKey.class, key).txId = txId;
        });
    }
}

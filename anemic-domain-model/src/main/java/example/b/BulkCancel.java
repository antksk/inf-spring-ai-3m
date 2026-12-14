package example.b;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static example.shared.Status.CANCELED;

@Service
public class BulkCancel {
    @PersistenceContext private EntityManager entityManager;
    @Transactional
    public int cancel(Long id) {
        return entityManager.createQuery("update Order o set o.status = :status where o.id = :id")
                .setParameter("status", CANCELED).setParameter("id", id).executeUpdate();
    }
}

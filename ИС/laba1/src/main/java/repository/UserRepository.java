package repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import model.User;

@Stateless
public class UserRepository {
    @PersistenceContext(unitName = "flatsPU")
    private EntityManager entityManager;

    public User getReference(long id) {
        return entityManager.getReference(User.class, id);
    }

    public User find(String username) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username).getResultStream().findFirst().orElse(null);
    }

    public Long create(String username, String passwordHash) {
        // The unique constraint also handles simultaneous registrations.
        List<?> ids = entityManager.createNativeQuery("INSERT INTO app_user (username, password_hash) "
                + "VALUES (?, ?) ON CONFLICT (username) DO NOTHING RETURNING id")
                .setParameter(1, username).setParameter(2, passwordHash).getResultList();
        return ids.isEmpty() ? null : ((Number) ids.get(0)).longValue();
    }
}

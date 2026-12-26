package dao;

import exception.DataAccessException;
import exception.DuplicateEmailException;
import model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.resource.transaction.spi.TransactionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class HibernateUserDao implements UserDao {
    private static final Logger log = LoggerFactory.getLogger(HibernateUserDao.class);
    private final SessionFactory sessionFactory;

    public HibernateUserDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public User save(User user) {
        Transaction transaction = null;
        try(Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(user);
            session.flush();
            transaction.commit();
            log.info("Сохранён пользователь id={}, email={}", user.getId(), user.getEmail());
            return user;
        } catch (ConstraintViolationException ex) {
            log.error("Конфликт уникальности при сохранении пользователя email={}", user.getEmail(), ex);
            rollbackQuietly(transaction, "save");
            throw new DuplicateEmailException(user.getEmail());
        } catch (Exception ex) {
            log.error("Ошибка при сохранении пользователя email={}", user.getEmail(), ex);
            rollbackQuietly(transaction, "save");
            throw new DataAccessException("Ошибка при сохранении пользователя", ex);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            User user = session.find(User.class, id);
            return Optional.ofNullable(user);
        } catch (Exception ex) {
            log.error("Ошибка при поиске пользователя id={}", id, ex);
            throw new DataAccessException("Ошибка при чтении пользователя id=" + id, ex);
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User u ORDER BY u.id", User.class).getResultList();
        } catch (Exception ex) {
            log.error("Ошибка при чтении списка пользователей", ex);
            throw new DataAccessException("Ошибка при чтении списка пользователей", ex);
        }
    }

    @Override
    public User update(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            User merged = session.merge(user);
            session.flush();
            transaction.commit();
            log.info("Обновлён пользователь id={}", merged.getId());
            return merged;
        } catch (Exception ex) {
            log.error("Ошибка при обновлении пользователя id={}", user.getId(), ex);
            rollbackQuietly(transaction, "update");
            throw new DataAccessException("Ошибка при обновлении пользователя id=" + user.getId(), ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            User user = session.find(User.class, id);
            if (user == null) {
                rollbackQuietly(transaction, "deleteById (not found)");
                return false;
            }
            session.remove(user);
            transaction.commit();
            log.info("Удалён пользователь id={}", id);
            return true;
        } catch (Exception ex) {
            log.error("Ошибка при удалении пользователя id={}", id, ex);
            rollbackQuietly(transaction, "deleteById");
            throw new DataAccessException("Ошибка при удалении пользователя id=" + id, ex);
        }
    }

    private void rollbackQuietly(Transaction transaction, String operation) {
        if (transaction == null) {
            return;
        }
        try {
            TransactionStatus status = transaction.getStatus();
            if (status ==TransactionStatus.ACTIVE || status == TransactionStatus.MARKED_ROLLBACK) {
                transaction.rollback();
            }
        } catch (Exception rollbackEx) {
            log.warn("Не удалось откатить транзакцию при операции {}", operation, rollbackEx);
        }
    }
}

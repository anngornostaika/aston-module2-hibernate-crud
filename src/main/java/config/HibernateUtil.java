package config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HibernateUtil {
    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);
    private static final SessionFactory SESSION_FACTORY  = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {

        try {
            Configuration configuration = new Configuration().configure();
            SessionFactory factory = configuration.buildSessionFactory();
            log.info("Hibernate SessionFactory успешно инициализирован");
            return factory;
        } catch (Exception e) {
            log.error("Ошибка инициализации Hibernate SessionFactory", e);
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return  SESSION_FACTORY;
    }

    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            try {
                SESSION_FACTORY.close();
                log.info("Hibernate SessionFactory закрыт");
            } catch (Exception e) {
                log.warn("Ошибка при закрытии Hibernate SessionFactory", e);
            }
        }
    }
}

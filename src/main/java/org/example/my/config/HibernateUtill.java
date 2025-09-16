package org.example.my.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Утильный класс для работы с Hibernate.
 */
public class HibernateUtill {
    //region Constants

    /**
     * Фабрика сессий Hibernate.
     */
    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    //endregion
    //region Static Methods

    /**
     * Построение фабрики сессий Hibernate.
     *
     * @return Фабрика сессий Hibernate.
     */
    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration().configure().buildSessionFactory();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации SessionFactory",  e);
        }
    }

    /**
     * Получение фабрики сессий Hibernate.
     *
     * @return Фабрика сессий Hibernate.
     */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    //endregion
}

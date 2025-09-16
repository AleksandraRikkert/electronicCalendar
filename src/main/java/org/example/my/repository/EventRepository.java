package org.example.my.repository;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.models.Category;
import org.example.my.models.Event;
import org.example.my.models.User;
import org.hibernate.SessionFactory;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с событиями.
 */
@Singleton
public class EventRepository extends HibernateRepository<Event> {
    //region Constructors

    @Inject
    public EventRepository(SessionFactory sessionFactory) {
        super(Event.class, sessionFactory);
    }

    //endregion
    //region Public

    /**
     * Находит список событий по заданной категории.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param category Категория события.
     *
     * @return Список событий по заданной категории.
     */
    public List<Event> findByCategory(User user, Category category) {
        String hql = "  FROM Event e WHERE e.category = :category AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("category", category)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список событий по важности.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param important Важность события.
     *
     * @return Список событий по важности.
     */
    public List<Event> findByImportant(User user, Boolean important) {
        String hql = "FROM Event e WHERE e.important = :important AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("important", important)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список событий по заданному времени начала события.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param startTime Время начала события.
     *
     * @return Список событий по заданному времени начала события
     */
    public List<Event> findByStartTime(User user, Instant startTime) {
        String hql = "FROM Event e WHERE e.startTime = :startTime AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("startTime", startTime)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список событий по заданному времени окончания события.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param endTime Время окончания события.
     *
     * @return Список событий по заданному времени окончания события.
     */
    public List<Event> findByEndTime(User user, Instant endTime) {
        String hql = "FROM Event e WHERE e.endTime = :endTime AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("endTime", endTime)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список событий по заданному периоду.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param startDate Дата начала периода.
     * @param endDate Дата окончания периода.
     *
     * @return Список событий по заданному периоду.
     */
    public List<Event> findByPeriod(User user, Instant startDate, Instant endDate) {
        String hql = """
        FROM Event e
        WHERE (e.startTime BETWEEN :startDate AND :endDate)
        AND (e.endTime BETWEEN :startDate AND :endDate)
        AND e.user = :user
        """;
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список событий, для которых необходимо отправить уведомления, для заданного пользователя.
     *
     * @param user Пользователь, которому принадлежат события.
     *
     * @return Список событий, для которых необходимо отправить уведомления, для заданного пользователя.
     */
    public List<Event> findReadyForNotification(User user) {
        Instant currentTime = Instant.now();
        Instant endTime = currentTime.plusSeconds(15 * 60);
        String hql = """
        
            FROM Event e
        WHERE
            (e.startTime BETWEEN :currentTime AND :endTime)
            AND e.notificationTime IS NULL
            AND e.user = :user
            AND e.important = true
        """;

        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("currentTime", currentTime)
                .setParameter("endTime", endTime)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит все события для заданного пользователя.
     *
     * @param user Текущий пользователь.
     *
     * @return Список всех событий для заданного пользователя.
     */
    public List<Event> findAllByUser(User user) {
        String hql = "FROM Event e WHERE e.user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Event.class)
                .setParameter("user", user)
                .list()
        );
    }

    //endregion
}

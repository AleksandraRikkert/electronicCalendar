package org.example.my.repository;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.models.Category;
import org.example.my.models.Task;
import org.example.my.models.User;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Репозиторий для работы с задачами.
 */
@Singleton
public class TaskRepository extends HibernateRepository<Task> {
    //region Constructors

    @Inject
    public TaskRepository(SessionFactory sessionFactory) {
        super(Task.class, sessionFactory);
    }

    //endregion
    //region Public

    /**
     * Находит список просроченных задач.
     *
     * @param user Пользователь, которому принадлежат задачи.
     *
     * @return Список просроченных задач.
     */
    public List<Task> findOverdueTasks(User user) {
        String hql = "FROM Task t WHERE t.deadline < :now AND t.completed = false AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("now", LocalDate.now())
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит список задач по заданному периоду.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param start Дата начала периода.
     * @param end Дата окончания периода.
     *
     * @return Список задач по заданному периоду.
     */
    public List<Task> findByPeriod(User user, LocalDate start, LocalDate end) {
        String hql = "FROM Task t WHERE t.deadline BETWEEN :start AND :end AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .setParameter("user", user)
                .list()
        );
    }

    /**
     * Находит список задач по заданному приоритету.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param priority Приоритет задачи.
     *
     * @return Список задач по заданному приоритету.
     */
    public List<Task> findByPriority(User user, byte priority) {
        String hql = "FROM Task t WHERE t.priority = :priority";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("priority", priority)
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит список выполненных задач.
     *
     * @param user Пользователь, которому принадлежат задачи.
     *
     * @return Список выполненных задач.
     */
    public List<Task> findCompleted(User user) {
        String hql = "FROM Task t WHERE t.completed = true AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит список невыполненных задач.
     *
     *@param user Пользователь, которому принадлежат задачи.
     *
     * @return Список невыполненных задач.
     */
    public List<Task> findNotCompleted(User user) {
        String hql = "FROM Task t WHERE t.completed = false AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит список задач по заданной категории.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param category Категория задачи.
     *
     * @return Список задач по заданной категории.
     */
    public List<Task> findByCategory(User user, Category category) {
        String hql = "  FROM Task t WHERE t.category = :category AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("category", category)
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит список задач по важности.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param important Важность задачи.
     *
     * @return Список задач по важности.
     */
    public List<Task> findByImportant(User user, Boolean important) {
        String hql = "  FROM Task t WHERE t.important = :important AND user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("important", important)
                .setParameter("user", user)
                .list());
    }

    /**
     * Находит все задачи пользователя.
     *
     * @param user Текущий пользователь.
     *
     * @return Список всех задач пользователя.
     */
    public List<Task> findAllByUser(User user) {
        String hql = "FROM Task t WHERE user = :user";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Task.class)
                .setParameter("user", user)
                .list()
        );
    }

    //endregion
}

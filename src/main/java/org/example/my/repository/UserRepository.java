package org.example.my.repository;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.models.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Репозиторий для работы с пользователями.
 */
@Singleton
public class UserRepository extends HibernateRepository<User> {
    //region Constructors

    @Inject
    public UserRepository(SessionFactory sessionFactory) {
        super(User.class, sessionFactory);
    }

    //endregion
    //region Public

    /**
     * Проверяет, существует ли пользователь с заданным именем пользователя.
     *
     * @param userName Имя пользователя для проверки.
     *
     * @return true, если пользователь с таким именем существует, иначе false.
     */
    public boolean existByUserName(String userName) {
        String hql = "SELECT EXISTS(SELECT 1 FROM User u WHERE u.userName = :userName)";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Boolean.class)
                .setParameter("userName", userName)
                .getSingleResult());
    }

    /**
     * Проверяет, существует ли пользователь с заданной электронной почтой.
     *
     * @param email Электронная почта для проверки.
     *
     * @return true, если пользователь с такой электронной почтой существует, иначе false.
     */
    public boolean existByEmail(String email) {
        String hql = "SELECT EXISTS(SELECT 1 FROM User u WHERE u.email = :email)";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, Boolean.class)
                .setParameter("email", email)
                .getSingleResult());
    }

    /**
     * Находит пользователя по его имени пользователя.
     *
     * @param userName Имя пользователя для поиска.
     *
     * @return Найденный пользователь или пустой Optional, если пользователь не найден.
     */
    public Optional<User> findByUserName(String userName) {
        String hql = "FROM User u WHERE u.userName = :userName";
        return this.sessionFactory.fromSession(session ->
            session.createQuery(hql, User.class)
                .setParameter("userName", userName)
                .uniqueResultOptional()
        );
    }

    //endregion
}

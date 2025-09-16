package org.example.my.services;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.models.User;
import org.example.my.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Сервис для работы с пользователями.
 */
@Singleton
public class UserService extends AbstractModelService<User, UserRepository> {
    //region Constructors

    @Inject
    public UserService(UserRepository repository) {
        super(User.class, repository);
    }

    //endregion
    //region Public

    /**
     * Регистрирует нового пользователя.
     *
     * @param userName Имя пользователя.
     * @param email Электронная почта пользователя.
     * @param passwordHash Хэш пароля пользователя.
     *
     * @return Зарегистрированный пользователь.
     *
     * @throws IllegalStateException Если пользователь с таким именем или электронной почтой уже существует.
     */
    public User register(String userName, String email, String passwordHash) {

        if (this.repository.existByUserName(userName)) {
            throw new IllegalStateException(String.format("Пользователь с именем '%s' уже существует", userName));
        }
        if (this.repository.existByEmail(email)) {
            throw new IllegalStateException(String.format("Пользователь с email '%s' уже существует", email));
        }

        User newUser = User.of(userName, email, passwordHash);
        return this.repository.save(newUser);
    }

    /**
     * Находит пользователя по его имени пользователя.
     *
     * @param userName Имя пользователя для поиска.
     *
     * @return Найденный пользователь или пустой Optional, если пользователь не найден.
     */
    public Optional<User> getByUserName(String userName) {
        return this.repository.findByUserName(userName);
    }

    /**
     * Обновляет персональные данные пользователя, включая пароль.
     *
     * @param user Пользователь для обновления.
     * @param userName Новое имя пользователя.
     * @param password Новый пароль.
     * @param email Новый email.
     *
     * @return Обновленный пользователь.
     */
    public User updatePersonalDataWithPassword(User user, String userName, String password, String email) {
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
        User updatedUser = user.toBuilder()
            .userName(userName)
            .passwordHash(hashedPassword)
            .email(email)
            .build();
        return this.repository.update(updatedUser);
    }

    /**
     * Обновляет персональные данные пользователя.
     *
     * @param user Пользователь для обновления.
     * @param userName Новое имя пользователя.*
     * @param email Новый email.
     *
     * @return Обновленный пользователь.
     */
    public User updatePersonalData(User user, String userName, String email) {
        User updatedUser = user.toBuilder()
            .userName(userName)
            .email(email)
            .build();
        return this.repository.update(updatedUser);
    }

    //endregion
}

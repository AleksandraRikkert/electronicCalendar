package org.example.my.services;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.my.models.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Сервис для аутентификации пользователей.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
@Singleton
public class AuthService {
    //region Fields

    private final UserService userService;

    private User currentUser;

    //endregion
    //region Public

    /**
     * Регистрирует нового пользователя.
     *
     * @param userName Имя пользователя.
     * @param email Электронная почта пользователя.
     * @param password Пароль пользователя.
     *
     * @return Зарегистрированный пользователь.
     */
    public User register(String userName, String email, String password) {

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
        return this.userService.register(userName, email, hashedPassword);
    }

    /**
     * Пытается аутентифицировать пользователя с заданными именем пользователя и паролем.
     * Если аутентификация успешна, сохраняет пользователя как текущего аутентифицированного пользователя.
     *
     * @param userName Имя пользователя.
     * @param password Пароль пользователя.
     *
     *  @return Аутентифицированный пользователь.
     */
    public User login(String userName, String password) {
        Optional<User> userOpt = this.userService.getByUserName(userName);
        if (userOpt.isPresent()) {

            User user = userOpt.get();
            if (BCrypt.checkpw(password, user.getPasswordHash())) {

                this.currentUser = user;
                return user;
            }

            throw new IllegalArgumentException("Некорректное имя пользователя или пароль");
        }

        throw new IllegalArgumentException("Некорректное имя пользователя или пароль");
    }

    /**
     * Возвращает текущего аутентифицированного пользователя.
     *
     * @return Текущий пользователь или пустой Optional, если пользователь не аутентифицирован.
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(this.currentUser);
    }

    //endregion
}

package org.example.my.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Пользователь.
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "users")
@Getter
public class User extends BaseModel {
    //region Fields

    /**
     * Имя пользователя.
     */
    @Column(nullable = false, unique = true, length = 50)
    private final String userName;

    /**
     * Хэш пароля.
     */
    @Column(nullable = false)
    private final String passwordHash;

    /**
     * Электронная почта.
     */
    @Column(nullable = false, unique = true, length = 100)
    private final String email;

    //endregion
    //region Static factories

    public static User of(String userName, String email, String passwordHash) {
        return User.builder()
            .userName(userName)
            .email(email)
            .passwordHash(passwordHash)
            .build();
    }

    //endregion
}

package org.example.my.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.dialect.BooleanDecoder;

import javax.annotation.Nullable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * Задача.
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "tasks")
@Getter
public class Task extends BaseModel {
    //region Fields

    /**
     * ID пользователя, связанного с задачей.
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private final User user;

    /**
     * Название задачи.
     */
    @Column(nullable = false, length = 100)
    private final String title;

    /**
     * Описание задачи.
     */
    @Column
    private final String description;

    /**
     * Приоритет задачи.
     */
    @Column(nullable = false)
    @ColumnDefault("0")
    private final byte priority;

    /**
     * Дедлайн задачи.
     */
    @Column
    private final LocalDate deadline;

    /**
     * Задача выполнена?
     */
    @Column(nullable = false)
    @ColumnDefault("false")
    private final boolean completed;

    /**
     * Задача является важным?
     */
    @Column(nullable = false)
    @ColumnDefault("false")
    private final boolean important;

    /**
     * Категория задачи.
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    //endregion
    //region Static factories

    public static Task of(
        User user,
        String title,
        String description,
        byte priority,
        LocalDate deadline,
        boolean completed,
        boolean important,
        Category category
    ) {
        return Task.builder()
            .user(user)
            .title(title)
            .description(description)
            .priority(priority)
            .deadline(deadline)
            .completed(completed)
            .important(important)
            .category(category)
            .build();
    }

    public static Task of(
        User user,
        String title,
        String description
    ) {
        return Task.builder()
            .user(user)
            .title(title)
            .description(description)
            .build();
    }

    //endregion
    //region Public

    /**
     * Обновляет категорию задачи.
     *
     * @param category Новая категория задачи.
     *
     * @return Обновленная задача.
     */
    public Task updateCategory(Category category) {
        return this.toBuilder()
            .category(category)
            .build();
    }

    /**
     * Обновляет приоритет задачи.
     *
     * @param priority Новый приоритет задачи.
     *
     * @return Обновленная задача.
     */
    public Task updatePriority(byte priority) {
        return this.toBuilder()
            .priority(priority)
            .build();
    }

    /**
     * Обновляет дедлайн задачи.
     *
     * @param deadline Новый дедлайн.
     *
     * @return Обновленная задача.
     */
    public Task updateDeadline(LocalDate deadline) {
        return this.toBuilder()
            .deadline(deadline)
            .build();
    }

    /**
     * Обновляет статус выполнения задачи.
     *
     * @param completed Новый статус выполнения.
     *
     * @return Обновленная задача.
     */
    public Task updateCompleted(boolean completed) {
        return this.toBuilder()
            .completed(completed)
            .build();
    }

    //endregion
}

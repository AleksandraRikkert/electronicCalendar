package org.example.my.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

/**
 * Событие.
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "events")
@Getter
public class Event extends BaseModel {
    //region Fields

    /**
     * Название события.
     */
    @Column(nullable = false, length = 100)
    private final String title;

    /**
     * ID пользователя, связанного с событием.
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private final User user;

    /**
     * Описание события.
     */
    @Column
    private final String description;

    /**
     * Время начала события.
     */
    @Column(nullable = false)
    private final Instant startTime;

    /**
     * Время окончания события.
     */
    @Column(nullable = false)
    private final Instant endTime;

    /**
     * Событие является важным?
     */
    @Column(nullable = false)
    @ColumnDefault("false")
    private final boolean important;

    /**
     * Категория события.
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    /**
     * Время уведомления о событии.
     */
    @Column
    private Instant notificationTime;

    //endregion
    //region Static factories

    public static Event of(
        String title,
        User user,
        String description,
        Instant startTime,
        Instant endTime,
        boolean important,
        Category category
    ) {
        return Event.builder()
            .title(title)
            .user(user)
            .description(description)
            .startTime(startTime)
            .endTime(endTime)
            .important(important)
            .category(category)
            .build();
    }

    //endregion
    //region Public

    /**
     * Событие проведено?
     *
     * @return да или нет.
     */
    public boolean isCompleted() {

        return Instant.now().isAfter(this.getEndTime());
    }

    /**
     * Пометить событие как уведомленное.
     *
     * @return новая копия события с установленным временем уведомления.
     */
    public Event markNotified() {
        return this.toBuilder()
            .notificationTime(Instant.now())
            .build();
    }

    //endregion
}

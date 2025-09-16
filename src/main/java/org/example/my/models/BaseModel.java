package org.example.my.models;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * Абстрактный класс, представляющий базовую модель.
 */
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@MappedSuperclass
public class BaseModel {
    //region Fields

    /**
     * ID модели.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private final Long id;

    /**
     * Момент времени создания модели.
     */
    @Column(nullable = false)
    private final Instant createdDate;

    /**
     * Версия модели.
     */
    @Version
    private final Long version;

    //endregion
}

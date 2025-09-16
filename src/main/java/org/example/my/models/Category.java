package org.example.my.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * Категории.
 */
@AllArgsConstructor
@Getter
public enum Category {
    //region Enum values

    WORK("Работа"),
    STUDY("Учеба"),
    HEALTH("Здоровье"),
    PERSONAL("Личное"),
    FAMILY("Семья"),
    FINANCE("Финансы"),
    TRAVEL("Путешествия/поездки"),
    SOCIAL("Социальное/друзья"),
    HOME("Домашние дела"),
    OTHER("Другое");

    //endregion
    //region Fields

    /**
     * Русское название категории.
     */
    private final String russianName;

    //endregion
    //region Public static

    /**
     * Получает enum значение из строки.
     *
     * @param name Русское название категории.
     *
     * @return Категория в виде enum значения.
     */
    public static Category fromRussianName(String name) {

        return Arrays.stream(Category.values())
            .filter(category -> category.getRussianName().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No category with Russian name: " + name));
    }

    //endregion
}

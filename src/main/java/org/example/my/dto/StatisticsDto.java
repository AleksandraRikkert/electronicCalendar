package org.example.my.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Статистика.
 */
@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StatisticsDto {
    //region Fields

    /**
     * Общее количество.
     */
    private int totalCount;

    /**
     * Количество выполненных.
     */
    private int completedCount;

    //endregion
    //region Static factories
    public static StatisticsDto of(
        int totalCount,
        int completedCount
    ) {
        return StatisticsDto.builder()
            .totalCount(totalCount)
            .completedCount(completedCount)
            .build();
    }
    //endregion

}

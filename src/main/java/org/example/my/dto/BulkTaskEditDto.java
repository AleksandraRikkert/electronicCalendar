package org.example.my.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.my.models.Category;

import java.time.LocalDate;

/**
 * DTO для массового редактирования задач.
 */
@AllArgsConstructor
@NoArgsConstructor(force = true)
@Getter
@Builder
public class BulkTaskEditDto {
    //region Fields

    /**
     * Категория задач.
     */
    private final Category category;

    /**
     * Приоритет задач.
     */
    private final Byte priority;

    /**
     * Дедлайн задач.
     */
    private final LocalDate deadline;

    //endregion
    //region Static factories

    public static BulkTaskEditDto of(Category category, Byte priority, LocalDate deadline) {

        return BulkTaskEditDto.builder()
            .category(category)
            .priority(priority)
            .deadline(deadline)
            .build();
    }

    //endregion
}

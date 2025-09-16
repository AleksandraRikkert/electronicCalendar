package org.example.my.ui;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import org.example.my.ElectronicCalendarApp;
import org.example.my.models.Category;
import org.example.my.models.Event;
import org.example.my.services.AuthService;

import javax.annotation.Nullable;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

/**
 * Диалоговое окно для создания или редактирования {@link Event}.
 * <p>
 * Диалог позволяет пользователю ввести:
 * <ul>
 *     <li>Название события</li>
 *     <li>Описание события</li>
 *     <li>Дату и время начала</li>
 *     <li>Дату и время окончания</li>
 *     <li>Категорию события</li>
 *     <li>Флаг "Важно"</li>
 * </ul>
 *
 * Результатом работы является объект {@link Event}, который формируется
 * на основе введённых данных. Если пользователь нажимает "Отмена",
 * результатом будет {@code null}.
 *
 * <p>Для выбора времени используется {@link Spinner} с шагом в 15 минут.</p>
 */
public final class EventDialog {
    //region Fields

    /**
     * Сервис аутентификации, используемый для получения текущего пользователя.
     */
    private static AuthService authService = ElectronicCalendarApp.injector.getInstance(AuthService.class);

    //endregion
    //region Public

    /**
     * Отображает диалоговое окно создания или редактирования события.
     *
     * @param existing существующее событие для редактирования
     *                 или {@code null}, если создаётся новое
     * @return новый или отредактированный {@link Event},
     *         либо {@code null}, если пользователь отменил действие
     */
    public static Event showDialog(@Nullable Event existing) {
        Dialog<Event> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новое событие" : "Редактировать событие");

        ButtonType okButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, cancelButtonType);

        TextField titleField = new TextField(existing != null ? existing.getTitle() : "");
        TextArea descField = new TextArea(existing != null ? existing.getDescription() : "");
        CheckBox importantCheck = new CheckBox("Важно");
        importantCheck.setSelected(existing != null && existing.isImportant());
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().setAll(Arrays.stream(Category.values()).map(Category::getRussianName).toList());
        if (existing != null) categoryBox.setValue(existing.getCategory().getRussianName());

        DatePicker startDate = new DatePicker(existing != null ? LocalDate.from(existing.getStartTime().atZone(ZoneId.systemDefault())) : null);
        Spinner<LocalTime> startTimeSpinner = createTimeSpinner(existing != null ? existing.getStartTime() : null);
        HBox startBox = new HBox(5, startDate, startTimeSpinner);

        DatePicker endDate = new DatePicker(existing != null ? LocalDate.from(existing.getEndTime().atZone(ZoneId.systemDefault())) : null);
        Spinner<LocalTime> endTimeSpinner = createTimeSpinner(existing != null ? existing.getEndTime() : null);
        HBox endBox = new HBox(5, endDate, endTimeSpinner);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);

        grid.add(new Label("Описание:"), 0, 1);
        grid.add(descField, 1, 1);

        grid.add(new Label("Начало:"), 0, 2);
        grid.add(startBox, 1, 2);

        grid.add(new Label("Окончание:"), 0, 3);
        grid.add(endBox, 1, 3);

        grid.add(new Label("Категория:"), 0, 4);
        grid.add(categoryBox, 1, 4);
        grid.add(importantCheck, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == okButtonType) {
                Instant start = LocalDateTime.of(
                    startDate.getValue(),
                    startTimeSpinner.getValue()
                ).atZone(ZoneId.systemDefault()).toInstant();

                Instant end = LocalDateTime.of(
                    endDate.getValue(),
                    endTimeSpinner.getValue()
                ).atZone(ZoneId.systemDefault()).toInstant();

                Event.EventBuilder builder = existing == null ? Event.builder() : existing.toBuilder();

                return builder
                    .title(titleField.getText())
                    .user(authService.getCurrentUser().orElseThrow())
                    .description(descField.getText())
                    .startTime(start)
                    .endTime(end)
                    .important(importantCheck.isSelected())
                    .category(Category.fromRussianName(categoryBox.getValue()))
                    .build();
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    //endregion
    //region Private

    /**
     * Создаёт {@link Spinner} для выбора времени с шагом в 15 минут.
     * <p>
     * Spinner позволяет как ввод вручную, так и выбор кнопками,
     * автоматически округляя минуты к ближайшему шагу.
     *
     * @param value начальное значение (Instant) или {@code null},
     *              если используется значение по умолчанию (09:00)
     * @return настроенный {@link Spinner} для выбора времени
     */
    private static Spinner<LocalTime> createTimeSpinner(@Nullable Instant value) {
        Spinner<LocalTime> spinner = new Spinner<>();
        spinner.setEditable(true);

        LocalTime initial = (value != null) ?
            LocalDateTime.ofInstant(value, ZoneId.systemDefault())
                .toLocalTime().withMinute((LocalDateTime.ofInstant(value, ZoneId.systemDefault()).getMinute() / 15) * 15)
            : LocalTime.of(9, 0);

        SpinnerValueFactory<LocalTime> factory = new SpinnerValueFactory<LocalTime>() {
            {
                setValue(initial);
            }

            @Override
            public void decrement(int steps) {
                setValue(getValue().minusMinutes(steps * 15));
            }

            @Override
            public void increment(int steps) {
                setValue(getValue().plusMinutes(steps * 15));
            }
        };

        factory.setConverter(new StringConverter<>() {
            final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            @Override
            public String toString(LocalTime time) {
                return time != null ? time.format(formatter) : "";
            }

            @Override
            public LocalTime fromString(String string) {
                try {
                    return string != null && !string.isBlank() ? LocalTime.parse(string, formatter) : initial;
                } catch (DateTimeParseException e) {
                    return initial;
                }
            }
        });

        spinner.setValueFactory(factory);

        return spinner;
    }

    //endregion
}

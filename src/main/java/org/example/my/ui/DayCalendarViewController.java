package org.example.my.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.example.my.ElectronicCalendarApp;
import org.example.my.models.Event;
import org.example.my.models.Task;
import org.example.my.services.AuthService;
import org.example.my.services.EventService;
import org.example.my.services.TaskService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Контроллер для отображения календаря в режиме «День».
 * <p>
 * Отображает временную сетку на 24 часа и визуализирует в ней события {@link Event} и задачи {@link Task}.
 * Для каждого часа создаётся отдельная строка, в которую могут быть добавлены элементы с информацией
 * о событиях и задачах, пересекающих данный час.
 * </p>
 *
 * <p>Использует сервисы:
 * <ul>
 *     <li>{@link AuthService} – для получения текущего пользователя</li>
 *     <li>{@link EventService} – для выборки событий за конкретный день</li>
 *     <li>{@link TaskService} – для выборки задач на конкретный день</li>
 * </ul>
 * </p>
 */
public class DayCalendarViewController implements CalendarViewController {
    //region Fields

    /** Основная сетка для отображения часов и событий. */
    @FXML private GridPane grid;

    /** Текущая отображаемая дата. */
    private LocalDate currentDate = LocalDate.now();

    /** Сервис аутентификации. */
    private AuthService authService = ElectronicCalendarApp.injector.getInstance(AuthService.class);
    /** Сервис работы с событиями. */
    private EventService eventService = ElectronicCalendarApp.injector.getInstance(EventService.class);
    /** Сервис работы с задачами. */
    private TaskService taskService = ElectronicCalendarApp.injector.getInstance(TaskService.class);

    /** Высота строки для одного часа. */
    private final double rowHeight = 40; // высота часа

    //endregion
    //region Public

    @FXML
    public void initialize() {
        redraw();
        drawEventsAndTasks();
    }

    @Override
    public void setDate(LocalDate date) {
        this.currentDate = date;
        redraw();
        drawEventsAndTasks();
    }

    //endregion
    //region Private

    /**
     * Перерисовывает базовую сетку календаря:
     * <ul>
     *     <li>Создаёт 24 строки для каждого часа</li>
     *     <li>В первой колонке отображает подписи времени (часы)</li>
     *     <li>Во второй колонке создаёт ячейки для событий</li>
     * </ul>
     */
    private void redraw() {
        grid.getChildren().clear();

        for (int h = 0; h < 24; h++) {
            Label hourLabel = new Label(String.format("%02d:00", h));
            hourLabel.setStyle("-fx-text-fill: gray; -fx-padding: 2 5 2 5;");
            grid.add(hourLabel, 0, h);

            StackPane cell = new StackPane();
            cell.setStyle("-fx-border-color: #ccc; -fx-min-height: " + rowHeight);
            grid.add(cell, 1, h);
        }

        ColumnConstraints col0 = new ColumnConstraints(60); // часы
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().setAll(col0, col1);
    }

    /**
     * Загружает и отрисовывает события и задачи текущего дня.
     * <p>
     * Для каждого часа проверяет, какие события и задачи попадают в этот интервал,
     * и отображает их в соответствующих ячейках.
     * </p>
     */
    private void drawEventsAndTasks() {
        LocalDateTime dayStart = currentDate.atStartOfDay();
        LocalDateTime dayEnd = currentDate.atTime(23, 59);

        List<Event> events = eventService.getByPeriod(
            authService.getCurrentUser().orElseThrow(),
            dayStart.atZone(ZoneId.systemDefault()).toInstant(),
            dayEnd.atZone(ZoneId.systemDefault()).toInstant()
        );

        List<Task> tasks = taskService.getByPeriod(
            authService.getCurrentUser().orElseThrow(),
            currentDate,
            currentDate
        );

        for (int hour = 0; hour < 24; hour++) {
            StackPane cell = (StackPane) getNodeFromGridPane(grid, 1, hour);
            if (cell == null) continue;
            cell.getChildren().clear();

            double hourStartMinutes = hour * 60.0;

            for (Event e : events) {
                LocalDateTime start = e.getStartTime().atZone(ZoneId.systemDefault()).toLocalDateTime();
                LocalDateTime end = e.getEndTime().atZone(ZoneId.systemDefault()).toLocalDateTime();

                double startMinutes = Math.max(0, (start.getHour() * 60 + start.getMinute()) - hourStartMinutes);
                double endMinutes = Math.min(60, (end.getHour() * 60 + end.getMinute()) - hourStartMinutes);
                if (endMinutes <= 0 || startMinutes >= 60) continue; // не пересекает

                double eventHeight = (endMinutes - startMinutes) / 60.0 * rowHeight;

                HBox eventBox = new HBox();
                eventBox.setStyle("-fx-background-color: lightblue; -fx-border-color: blue;");
                eventBox.setPrefHeight(eventHeight);
                eventBox.setMaxHeight(eventHeight);
                eventBox.setMinHeight(eventHeight);
                eventBox.setTranslateY(startMinutes / 60.0 * rowHeight);
                eventBox.setPrefWidth(cell.getWidth());

                Tooltip tooltip = new Tooltip(start.toLocalTime() + " - " + end.toLocalTime() + ": " + e.getTitle());
                tooltip.setShowDelay(Duration.millis(0));
                Tooltip.install(eventBox, tooltip);

                cell.getChildren().add(eventBox);
            }

            for (Task t : tasks) {
                LocalDateTime deadline = t.getDeadline().atTime(0, 0);
                if (deadline.getHour() != hour) continue;

                HBox taskBox = new HBox();
                taskBox.setStyle("-fx-background-color: lightgreen; -fx-border-color: green;");
                taskBox.setPrefHeight(rowHeight);
                taskBox.setMaxHeight(rowHeight);
                taskBox.setMinHeight(rowHeight);
                taskBox.setPrefWidth(cell.getWidth());

                Tooltip tooltip = new Tooltip(t.getTitle());
                tooltip.setShowDelay(Duration.millis(0));
                Tooltip.install(taskBox, tooltip);

                cell.getChildren().add(taskBox);
            }
        }
    }

    /**
     * Вспомогательный метод для поиска узла в {@link GridPane} по координатам.
     *
     * @param gridPane сетка
     * @param col индекс колонки
     * @param row индекс строки
     * @return найденный узел или {@code null}, если не найден
     */
    private static javafx.scene.Node getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            Integer c = GridPane.getColumnIndex(node);
            Integer r = GridPane.getRowIndex(node);
            if (c != null && r != null && c == col && r == row) return node;
        }
        return null;
    }

    //endregion
}

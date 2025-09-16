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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class WeekCalendarViewController implements CalendarViewController {
    //region Fields

    @FXML private GridPane grid;

    private LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);

    private AuthService authService = ElectronicCalendarApp.injector.getInstance(AuthService.class);
    private EventService eventService = ElectronicCalendarApp.injector.getInstance(EventService.class);
    private TaskService taskService = ElectronicCalendarApp.injector.getInstance(TaskService.class);

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.redraw();
        this.drawEventsAndTasks();
    }

    /**
     *
     * @param date Дата, с которой нужно обновить отображение.
     */
    @Override
    public void setDate(LocalDate date) {
        this.weekStart = date.with(DayOfWeek.MONDAY);
        this.redraw();
        this.drawEventsAndTasks();
    }

    /**
     * Перерисовывает отображение.
     */
    private void redraw() {
        this.grid.getChildren().clear();

        for (int d = 0; d < 7; d++) {
            LocalDate day = this.weekStart.plusDays(d);
            Label dayLabel = new Label(day.format(DateTimeFormatter.ofPattern("EEE dd.MM")));
            dayLabel.setStyle("-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            this.grid.add(dayLabel, d + 1, 0);
        }

        for (int hour = 0; hour < 24; hour++) {
            Label hourLabel = new Label(String.format("%02d:00", hour));
            hourLabel.setStyle("-fx-text-fill: gray; -fx-padding: 2 5 2 5;");
            this.grid.add(hourLabel, 0, hour + 1);

            for (int d = 0; d < 7; d++) {
                StackPane cell = new StackPane();
                cell.setStyle("-fx-border-color: #ccc; -fx-min-height: 25;");
                this.grid.add(cell, d + 1, hour + 1);
            }
        }
    }

    /**
     * Отрисовывает отображение событий и задач.
     */
    private void drawEventsAndTasks() {
        LocalDate weekEnd = this.weekStart.plusDays(6);


        Map<LocalDate, List<Task>> taskMap = taskService.getByPeriod(
            authService.getCurrentUser().orElseThrow(),
            this.weekStart,
            weekEnd
        ).stream().collect(Collectors.groupingBy(Task::getDeadline));

        Map<LocalDate, List<Event>> eventMap = eventService.getByPeriod(
            authService.getCurrentUser().orElseThrow(),
            this.weekStart.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant(),
            weekEnd.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant()
        ).stream().collect(Collectors.groupingBy(e -> LocalDate.ofInstant(e.getStartTime(), ZoneId.systemDefault())));

        double rowHeight = 25.0;
        double rectWidth = 20.0;
        double spacing = 5.0;

        for (int d = 0; d < 7; d++) {
            LocalDate day = this.weekStart.plusDays(d);

            for (int hour = 0; hour < 24; hour++) {
                StackPane cell = (StackPane) getNodeFromGridPane(this.grid, d + 1, hour + 1);
                if (cell == null) continue;
                cell.getChildren().clear();

                List<Event> events = eventMap.getOrDefault(day, Collections.emptyList());
                int eventIndex = 0;
                for (Event e : events) {
                    LocalDateTime start = e.getStartTime().atZone(ZoneId.systemDefault()).toLocalDateTime();
                    LocalDateTime end = e.getEndTime().atZone(ZoneId.systemDefault()).toLocalDateTime();

                    LocalDateTime hourStart = day.atTime(hour, 0);
                    LocalDateTime hourEnd = day.atTime(hour, 59, 59);
                    if (end.isAfter(hourStart) && start.isBefore(hourEnd)) {
                        double startMinutes = Math.max(0, java.time.Duration.between(hourStart, start).toMinutes());
                        double endMinutes = Math.min(60, java.time.Duration.between(hourStart, end).toMinutes());
                        double eventHeight = (endMinutes - startMinutes) / 60.0 * rowHeight;

                        Region rect = new Region();
                        rect.setStyle("-fx-background-color: lightblue; -fx-border-color: blue;");
                        rect.setPrefHeight(eventHeight);
                        rect.setPrefWidth(rectWidth);
                        rect.setTranslateY(startMinutes / 60.0 * rowHeight);
                        rect.setTranslateX(eventIndex * (rectWidth + spacing));

                        Tooltip tooltip = new Tooltip(start.toLocalTime() + " - " + end.toLocalTime() + ": " + e.getTitle());
                        tooltip.setShowDelay(Duration.millis(0));
                        Tooltip.install(rect, tooltip);

                        cell.getChildren().add(rect);
                        eventIndex++;
                    }
                }

                List<Task> tasks = taskMap.getOrDefault(day, Collections.emptyList());
                int taskIndex = 0;
                for (Task t : tasks) {
                    LocalDateTime deadline = t.getDeadline().atTime(12, 0); // ставим в полдень
                    if (deadline.getHour() == hour) {
                        Region rect = new Region();
                        rect.setStyle("-fx-background-color: lightgreen; -fx-border-color: darkgreen;");
                        rect.setPrefHeight(rowHeight / 2.0);
                        rect.setPrefWidth(rectWidth);
                        rect.setTranslateY(rowHeight / 4.0);
                        rect.setTranslateX((eventIndex + taskIndex) * (rectWidth + spacing));

                        Tooltip tooltip = new Tooltip(t.getTitle());
                        tooltip.setShowDelay(Duration.millis(0));
                        Tooltip.install(rect, tooltip);

                        cell.getChildren().add(rect);
                        taskIndex++;
                    }
                }
            }
        }
    }

    /**
     * Вспомогательный метод для поиска ячеек в GridPane.
     *
     * @param gridPane Таблица.
     * @param col Столбец.
     * @param row Ряд.
     *
     * @return Найденную ячейку или null, если ячейка не найдена.
     */
    private static javafx.scene.Node getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) != null && GridPane.getRowIndex(node) != null) {
                if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                    return node;
                }
            }
        }
        return null;
    }
}

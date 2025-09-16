package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import lombok.RequiredArgsConstructor;
import org.example.my.models.Event;
import org.example.my.models.Task;
import org.example.my.services.AuthService;
import org.example.my.services.EventService;
import org.example.my.services.TaskService;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Контроллер для отображения статистики по задачам и событиям.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class StatisticController {
    //region Fields

    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;

    @FXML private PieChart tasksPieChart;
    @FXML private PieChart eventsPieChart;

    @FXML private Label completedTasksLabel;
    @FXML private Label eventsLabel;

    private final AuthService authService;
    private final EventService eventService;
    private final TaskService taskService;

    //endregion
    //region Public

    @FXML
    public void initialize() {
        fromDatePicker.setValue(LocalDate.now().minusWeeks(1));
        toDatePicker.setValue(LocalDate.now());

        this.loadStatistics();
    }

    //endregion
    //region Private

    /**
     * Загрузка статистики и обновление графиков.
     */
    @FXML
    private void loadStatistics() {
        Instant from = Instant.from(this.fromDatePicker.getValue().atStartOfDay().atZone(ZoneId.systemDefault()));
        Instant to = Instant.from(this.toDatePicker.getValue().atTime(23, 59, 59).atZone(ZoneId.systemDefault()));

        List<Event> events = this.eventService.getByPeriod(this.authService.getCurrentUser().orElseThrow(), from, to);

        long pastEvents = events.stream()
            .filter(e -> e.getStartTime().isBefore(Instant.now()))
            .count();
        long upcomingEvents = events.size() - pastEvents;

        List<Task> tasks = this.taskService.getByPeriod(
            this.authService.getCurrentUser().orElseThrow(),
            LocalDate.from(from.atZone(ZoneId.systemDefault())),
            LocalDate.from(to.atZone(ZoneId.systemDefault()))
        );

        long completedTasksCount = tasks.stream().filter(Task::isCompleted).count();
        long totalTasks = tasks.size();

        this.completedTasksLabel.setText("Выполненные задачи: " + completedTasksCount + " / " + totalTasks);
        this.eventsLabel.setText("События: " + events.size());

        this.tasksPieChart.getData().clear();
        if (totalTasks > 0) {
            double completedPercent = (completedTasksCount * 100.0) / totalTasks;
            double notCompletedPercent = 100.0 - completedPercent;

            this.tasksPieChart.getData().add(new PieChart.Data(
                String.format("Выполнено (%.1f%%)", completedPercent),
                completedTasksCount
            ));
            this.tasksPieChart.getData().add(new PieChart.Data(
                String.format("Не выполнено (%.1f%%)", notCompletedPercent),
                totalTasks - completedTasksCount
            ));
        }

        this.eventsPieChart.getData().clear();
        if (events.size() > 0) {
            double pastPercent = (pastEvents * 100.0) / events.size();
            double upcomingPercent = 100.0 - pastPercent;

            this.eventsPieChart.getData().add(new PieChart.Data(
                String.format("Прошедшие (%.1f%%)", pastPercent),
                pastEvents
            ));
            this.eventsPieChart.getData().add(new PieChart.Data(
                String.format("Предстоящие (%.1f%%)", upcomingPercent),
                upcomingEvents
            ));
        }
    }

    //endregion
}

package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.my.ElectronicCalendarApp;
import org.example.my.models.Event;
import org.example.my.models.Task;
import org.example.my.services.AuthService;
import org.example.my.services.EventService;
import org.example.my.services.TaskService;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Контроллер представления календаря по месяцам.
 * <p>
 * Отвечает за отображение календарной сетки на месяц, загрузку событий и задач,
 * их визуализацию в виде индикаторов и масштабирование под размер контейнера.
 */
public class MonthCalendarViewController implements CalendarViewController {
    //region Fields

    @FXML private StackPane container;
    @FXML private Group calendarGroup;
    @FXML private GridPane calendarGrid;

    private YearMonth currentMonth =  YearMonth.now();
    private Map<LocalDate, List<Event>> eventMap = new HashMap<>();
    private Map<LocalDate, List<Task>> taskMap;

    private AuthService authService = ElectronicCalendarApp.injector.getInstance(AuthService.class);
    private EventService eventService = ElectronicCalendarApp.injector.getInstance(EventService.class);
    private TaskService taskService = ElectronicCalendarApp.injector.getInstance(TaskService.class);

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.redraw();

        Rectangle clip = new Rectangle();
        this.container.setClip(clip);
        ChangeListener<Number> clipUpdater = (obs, oldV, newV) -> {
            clip.setWidth(this.container.getWidth());
            clip.setHeight(this.container.getHeight());
        };
        this.container.widthProperty().addListener(clipUpdater);
        this.container.heightProperty().addListener(clipUpdater);

        ChangeListener<Number> sizeListener = (obs, oldV, newV) -> this.requestScale();
        this.container.widthProperty().addListener(sizeListener);
        this.container.heightProperty().addListener(sizeListener);

        this.calendarGrid.widthProperty().addListener(sizeListener);
        this.calendarGrid.heightProperty().addListener(sizeListener);

        this.calendarGrid.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::requestScale);
            }
        });
    }

    @Override
    public void setDate(LocalDate date) {
        this.currentMonth = YearMonth.from(date);
        this.redraw();
    }


    /**
     * Перерисовывает календарную сетку для текущего месяца.
     * Загружает события и задачи, строит ячейки календаря с индикаторами.
     */
    private void redraw() {
        this.calendarGrid.getChildren().clear();
        this.taskMap =
            this.taskService.getByPeriod(
                this.authService.getCurrentUser().orElseThrow(),
                    this.currentMonth.atDay(1),
                    this.currentMonth.atEndOfMonth()).stream()
                        .collect(Collectors.groupingBy(Task::getDeadline));

        this.eventMap = this.eventService.getByPeriod(
            this.authService.getCurrentUser().orElseThrow(),
            Instant.from(this.currentMonth.atDay(1).atStartOfDay().atZone(ZoneId.systemDefault())),
            Instant.from(this.currentMonth.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneId.systemDefault()))
            ).stream()
            .collect(Collectors.groupingBy(e -> LocalDate.ofInstant(e.getStartTime(), ZoneId.systemDefault())));

        DayOfWeek[] daysOfWeek = DayOfWeek.values();
        for (int i = 0; i < daysOfWeek.length; i++) {
            Label dayLabel = new Label(daysOfWeek[i].getDisplayName(TextStyle.FULL, Locale.of("Ru")));
            dayLabel.setStyle("-fx-font-weight: bold; -fx-alignment: center;");
            this.calendarGrid.add(dayLabel, i, 0);
        }

        LocalDate firstDay = this.currentMonth.atDay(1);
        int dayOfWeek = firstDay.getDayOfWeek().getValue() - 1;

        int daysInMonth = this.currentMonth.lengthOfMonth();
        int row = 1;
        int col = dayOfWeek;

        double cellMinW = 100;
        double cellMinH = 80;

        for (int day = 1; day <= daysInMonth; day++) {
            VBox cell = this.createDayCell(day);
            cell.setMinSize(cellMinW, cellMinH);
            this.calendarGrid.add(cell, col, row);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }

        Platform.runLater(this::requestScale);
    }

    //endregion
    //region Private


    /**
     * Создаёт ячейку календаря для указанного дня.
     * <p>
     * В ячейке отображается номер дня, а также индикаторы событий и задач.
     *
     * @param day День месяца.
     * @return VBox — визуальная ячейка дня.
     */
    private VBox createDayCell(int day) {
        VBox box = new VBox(2);
        box.setStyle("-fx-border-color: lightgray; -fx-padding: 5; -fx-alignment: top-left;");

        Label dayLabel = new Label(String.valueOf(day));
        dayLabel.setStyle("-fx-font-weight: bold;");

        box.getChildren().add(dayLabel);

        LocalDate cellDate = this.currentMonth.atDay(day);

        List<Event> cellEvents = this.eventMap.getOrDefault(cellDate, Collections.emptyList());
        for (Event e : cellEvents) {
            Circle indicator = new Circle(5, Color.BLUE); // или цвет по категории
            Tooltip tooltip = new Tooltip(
                e.getStartTime().atZone(ZoneId.systemDefault()).toLocalTime().toString() + " - " + e.getTitle()
            );
            tooltip.setShowDelay(Duration.millis(0));
            Tooltip.install(indicator, tooltip);
            box.getChildren().add(indicator);
        }

        List<Task> cellTasks = this.taskMap.getOrDefault(cellDate, Collections.emptyList());
        for (Task t : cellTasks) {
            Circle indicator = new Circle(5, Color.GREEN); // можно другой цвет
            Tooltip tooltip = new Tooltip(t.getTitle());
            tooltip.setShowDelay(Duration.millis(0));
            Tooltip.install(indicator, tooltip);
            box.getChildren().add(indicator);
        }

        return box;
    }

    /**
     * Запрашивает масштабирование календаря.
     * Если вызвано не в FX-потоке — делегирует вызов через {@link Platform#runLater(Runnable)}.
     */
    private void requestScale() {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(this::scaleToFit);
        } else {
            this.scaleToFit();
        }
    }

    /**
     * Подбирает масштаб отображения календарной сетки под доступное пространство контейнера.
     * Масштаб ограничен минимальным (0.1) и максимальным (1.0) значениями.
     */
    private void scaleToFit() {
        if (this.container.getWidth() <= 0 || this.container.getHeight() <= 0) {
            return;
        }

        this.calendarGrid.applyCss();
        this.calendarGrid.layout();

        Bounds b = this.calendarGrid.getBoundsInLocal();
        double contentW = b.getWidth();
        double contentH = b.getHeight();

        if (contentW <= 0 || contentH <= 0) {
            return;
        }

        double padding = 20.0;
        double availableW = Math.max(1, this.container.getWidth() - padding);
        double availableH = Math.max(1, this.container.getHeight() - padding);

        double scale = Math.min(availableW / contentW, availableH / contentH);
        if (scale > 1.0) {
            scale = 1.0;
        }
        if (scale <= 0.0) {
            scale = 0.1;
        }

        this.calendarGroup.setScaleX(scale);
        this.calendarGroup.setScaleY(scale);
    }

    //endregion
}

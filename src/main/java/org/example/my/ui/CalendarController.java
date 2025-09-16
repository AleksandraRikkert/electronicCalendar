package org.example.my.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Контроллер календаря.
 * <p>
 * Управляет переключением между дневным, недельным и месячным режимами отображения,
 * а также обеспечивает навигацию по датам (вперёд/назад).
 * Использует FXML-представления для подгрузки разных режимов (dayView, weekView, monthView).
 * </p>
 */
public class CalendarController {
    //region Fields

    /** Заголовок календаря (отображает текущую дату, неделю или месяц). */
    @FXML private Label titleLabel;

    /** Кнопки переключения на предыдущий и следующий период. */
    @FXML private Button prevBtn, nextBtn;

    /** Контейнер, в который подгружается выбранное FXML-представление календаря. */
    @FXML private StackPane calendarContainer;

    /** Переключатели режимов просмотра календаря. */
    @FXML private RadioButton dayViewBtn;
    @FXML private RadioButton weekViewBtn;
    @FXML private RadioButton monthViewBtn;

    /** Группа переключателей для управления режимом отображения. */
    @FXML private ToggleGroup viewToggleGroup;

    /** Текущая дата (используется для дневного и недельного отображения). */
    private LocalDate currentDate = LocalDate.now();

    /** Текущий месяц (используется для месячного отображения). */
    private YearMonth currentMonth = YearMonth.now();

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.loadView("monthView.fxml");

        this.viewToggleGroup = new ToggleGroup();

        this.dayViewBtn.setToggleGroup(this.viewToggleGroup);
        this.weekViewBtn.setToggleGroup(this.viewToggleGroup);
        this.monthViewBtn.setToggleGroup(this.viewToggleGroup);

        this.dayViewBtn.setOnAction(e -> { this.updateTitle(); this.loadView("dayView.fxml"); });
        this.weekViewBtn.setOnAction(e -> { this.updateTitle(); this.loadView("weekView.fxml"); });
        this.monthViewBtn.setOnAction(e -> { this.updateTitle(); this.loadView("monthView.fxml"); });

        this.updateTitle();

        this.prevBtn.setOnAction(e -> this.navigate(-1));
        this.nextBtn.setOnAction(e -> this.navigate(1));
    }

    //endregion
    //region Private

    /**
     * Навигация по календарю вперёд или назад.
     *
     * @param step количество шагов:
     * <ul>
     *     <li>Для дневного режима — дни</li>
     *     <li>Для недельного режима — недели</li>
     *     <li>Для месячного режима — месяцы</li>
     * </ul>
     */
    private void navigate(int step) {
        if (this.dayViewBtn.isSelected()) {
            this.currentDate = this.currentDate.plusDays(step);
        } else if (this.weekViewBtn.isSelected()) {
            this.currentDate = this.currentDate.plusWeeks(step);
        } else if (this.monthViewBtn.isSelected()) {
            this.currentDate = this.currentDate.plusMonths(step);
            this.currentMonth = this.currentMonth.plusMonths(step);
        }
        this.updateTitle();
        this.reloadCurrentView();
    }

    /**
     * Обновляет заголовок календаря в зависимости от текущего режима:
     * <ul>
     *     <li>День — отображает конкретную дату</li>
     *     <li>Неделя — отображает дату начала недели (понедельник)</li>
     *     <li>Месяц — отображает название месяца и год (на русском языке)</li>
     * </ul>
     */
    private void updateTitle() {
        if (this.dayViewBtn.isSelected()) {
            this.titleLabel.setText("День: " + this.currentDate);
        } else if (this.weekViewBtn.isSelected()) {
            this.titleLabel.setText("Неделя от " + this.currentDate.with(java.time.DayOfWeek.MONDAY));
        } else {
            this.titleLabel.setText(this.currentMonth.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.forLanguageTag("ru")) + " " + this.currentMonth.getYear());
        }
    }

    /**
     * Перезагружает текущее представление календаря (день, неделя или месяц)
     * в зависимости от выбранного переключателя.
     */
    private void reloadCurrentView() {
        if (this.dayViewBtn.isSelected()) {
            this.loadView("dayView.fxml");
        } else if (this.weekViewBtn.isSelected()) {
            this.loadView("weekView.fxml");
        } else {
            this.loadView("monthView.fxml");
        }
    }

    /**
     * Загружает FXML-представление календаря.
     *
     * @param fxmlFile имя FXML-файла (например, "dayView.fxml").
     * @throws RuntimeException если загрузка файла завершилась ошибкой.
     */
    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            Parent view = loader.load();
            CalendarViewController controller = loader.getController();
            controller.setDate(this.currentDate);
            this.calendarContainer.getChildren().setAll(view);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки: " + fxmlFile, e);
        }
    }

    //endregion
}

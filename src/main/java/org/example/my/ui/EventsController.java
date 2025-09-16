package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import lombok.RequiredArgsConstructor;
import org.example.my.models.Category;
import org.example.my.models.Event;
import org.example.my.services.AuthService;
import org.example.my.services.EventService;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Контроллер для экрана управления событиями.
 * <p>
 * Отвечает за отображение списка {@link Event} в таблице с возможностью:
 * <ul>
 *     <li>Просмотра всех событий в виде таблицы</li>
 *     <li>Фильтрации событий по категории и признаку "важно"</li>
 *     <li>Создания новых событий</li>
 *     <li>Редактирования выбранного события</li>
 *     <li>Удаления выбранного события</li>
 * </ul>
 *
 * <p>События хранятся во внутреннем списке {@link #events}, отображение
 * основано на {@link FilteredList}, чтобы динамически применять фильтры.</p>
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class EventsController {
    //region Fields

    @FXML private TableView<Event> eventsTable;
    @FXML private TableColumn<Event, String> titleCol;
    @FXML private TableColumn<Event, String> startCol;
    @FXML private TableColumn<Event, String> endCol;
    @FXML private TableColumn<Event, String> categoryCol;
    @FXML private TableColumn<Event, Boolean> importantCol;
    @FXML private TableColumn<Event, String> descriptionCol;

    @FXML private ComboBox<String> categoryFilter;
    @FXML private CheckBox importantFilter;

    private final ObservableList<Event> events = FXCollections.observableArrayList();
    private final FilteredList<Event> filteredEvents = new FilteredList<>(this.events, e -> true);

    private final AuthService authService;
    private final EventService eventService;

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.titleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

        this.startCol.setCellValueFactory(cell ->
            new SimpleStringProperty(fmt.format(cell.getValue().getStartTime())));
        this.endCol.setCellValueFactory(cell ->
            new SimpleStringProperty(fmt.format(cell.getValue().getEndTime())));

        this.categoryCol.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getCategory().getRussianName()));

        this.importantCol.setCellValueFactory(cell ->
            new SimpleBooleanProperty(cell.getValue().isImportant()));
        this.importantCol.setCellFactory(CheckBoxTableCell.forTableColumn(this.importantCol));

        this.descriptionCol.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getDescription()));

        this.categoryFilter.getItems().add(null);
        this.categoryFilter.getItems().addAll(Arrays.stream(Category.values()).map(Category::getRussianName).toList());
        this.categoryFilter.setPromptText("Категория");

        this.importantFilter.setText("Только важные");

        Runnable updateFilter = () -> {
            this.filteredEvents.setPredicate(event -> {
                if (event == null) return false;

                if (this.categoryFilter.getValue() != null &&
                    !event.getCategory().getRussianName().equals(categoryFilter.getValue())) {
                    return false;
                }

                if (importantFilter.isSelected() && !event.isImportant()) {
                    return false;
                }

                return true;
            });
        };

        this.categoryFilter.valueProperty().addListener((obs, oldV, newV) -> updateFilter.run());
        this.importantFilter.selectedProperty().addListener((obs, oldV, newV) -> updateFilter.run());

        this.loadEvents();

        this.eventsTable.setItems(this.filteredEvents);
    }

    /**
     * Загружает список событий из {@link EventService}
     * и обновляет таблицу.
     */
    public void loadEvents() {
        this.events.setAll(this.eventService.getAllByUser(this.authService.getCurrentUser().orElseThrow()));
    }

    //endregion
    //region Private

    /**
     * Обработчик кнопки "Добавить".
     * <p>Открывает {@link EventDialog} для создания нового события
     * и сохраняет его через {@link EventService}, если пользователь
     * подтвердил изменения.</p>
     */
    @FXML
    private void onAdd() {
        Event newEvent = EventDialog.showDialog(null);
        if (newEvent != null) {
            this.events.add(newEvent);
            this.eventService.create(newEvent);
            this.loadEvents();
        }
    }


    /**
     * Обработчик кнопки "Редактировать".
     * <p>Открывает {@link EventDialog} для выбранного события,
     * применяет изменения и обновляет данные через {@link EventService}.</p>
     */
    @FXML
    private void onEdit() {
        Event selected = this.eventsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Event updated = EventDialog.showDialog(selected);
            if (updated != null) {
                this.eventService.update(updated);
                this.loadEvents();
            }
        }
    }

    /**
     * Обработчик кнопки "Удалить".
     * <p>Удаляет выбранное событие из списка и базы данных
     * через {@link EventService}.</p>
     */
    @FXML
    private void onDelete() {
        Event selected = this.eventsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            this.events.remove(selected);
            this.eventService.delete(selected);
            this.loadEvents();
        }
    }
}

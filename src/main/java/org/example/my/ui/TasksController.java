package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import lombok.RequiredArgsConstructor;
import org.example.my.dto.BulkTaskEditDto;
import org.example.my.models.Category;
import org.example.my.models.Task;
import org.example.my.services.AuthService;
import org.example.my.services.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Контроллер для работы с задачами.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class TasksController {
    //region Fields

    @FXML private TableView<Task> tasksTable;
    @FXML private TableColumn<Task, String> titleCol;
    @FXML private TableColumn<Task, Number> priorityCol;
    @FXML private TableColumn<Task, String> categoryCol;
    @FXML private TableColumn<Task, String> deadlineCol;
    @FXML private TableColumn<Task, Boolean> doneCol;
    @FXML private TableColumn<Task, Boolean> importantCol;
    @FXML private TableColumn<Task, String> descriptionCol;

    @FXML private ComboBox<Integer> priorityFilter;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private CheckBox doneFilter;
    @FXML private CheckBox importantFilter;
    @FXML private CheckBox explanatoryFilter;

    @FXML private DatePicker fromDateFilter;
    @FXML private DatePicker toDateFilter;

    private final ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final FilteredList<Task> filteredTasks = new FilteredList<>(this.tasks, t -> true);

    private final AuthService authService;
    private final TaskService taskService;

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.titleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        this.priorityCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getPriority()));
        this.categoryCol.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getCategory().getRussianName())
        );

        this.deadlineCol.setCellValueFactory(cell ->
            new SimpleStringProperty(DateTimeFormatter.ofPattern("dd.MM.yyyy").format(cell.getValue().getDeadline())));
        this.doneCol.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isCompleted()));
        this.doneCol.setCellFactory(CheckBoxTableCell.forTableColumn(this.doneCol));
        this.importantCol.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isImportant()));
        this.importantCol.setCellFactory(CheckBoxTableCell.forTableColumn(this.importantCol));
        this.descriptionCol.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getDescription()));

        this.priorityFilter.getItems().add(null); // "все"
        for (int i = 1; i <= 5; i++) {
            this.priorityFilter.getItems().add(i);
        }
        this.priorityFilter.setValue(null);

        this.categoryFilter.getItems().add(null); // "все"
        this.categoryFilter.getItems().addAll(Arrays.stream(Category.values()).map(Category::getRussianName).toList());
        this.categoryFilter.setPromptText("Категория");

        this.priorityFilter.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.categoryFilter.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.doneFilter.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.importantFilter.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.explanatoryFilter.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.fromDateFilter.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        this.toDateFilter.valueProperty().addListener((obs, oldV, newV) -> applyFilters());

        this.loadTasks();
        this.tasksTable.setItems(this.filteredTasks);
        this.tasksTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    public void loadTasks() {
        this.tasks.setAll(this.taskService.getAllByUser(this.authService.getCurrentUser().orElseThrow()));
        this.applyFilters();
    }

    //endregion
    //region Private

    /**
     * Применение фильтров.
     */
    private void applyFilters() {
        Integer priority = this.priorityFilter.getValue();
        String category = this.categoryFilter.getValue();
        boolean onlyDone = this.doneFilter.isSelected();
        boolean onlyImportant = this.importantFilter.isSelected();
        boolean onlyExplanatory = this.explanatoryFilter.isSelected();
        LocalDate from = this.fromDateFilter.getValue();
        LocalDate to = this.toDateFilter.getValue();

        this.filteredTasks.setPredicate(task -> {
            if (priority != null && task.getPriority() != priority) return false;
            if (category != null && !task.getCategory().getRussianName().equals(category)) return false;
            if (onlyDone && !task.isCompleted()) return false;
            if (onlyImportant && !task.isImportant()) return false;
            if (onlyExplanatory && !(!task.isCompleted() && task.getDeadline().isBefore(LocalDate.now()))) return false;
            if (from != null && (task.getDeadline() == null || task.getDeadline().isBefore(from))) return false;
            if (to != null && (task.getDeadline() == null || task.getDeadline().isAfter(to))) return false;

            return true;
        });
    }

    /**
     * Обработка события нажатия на кнопку добавление задачи.
     */
    @FXML
    private void onAdd() {
        Task newTask = TaskDialog.showDialog(null);
        if (newTask != null) {
            this.tasks.add(newTask);
            this.taskService.create(newTask);
            this.loadTasks();
        }
    }

    /**
     * Обработка события нажатия на кнопку изменения задачи.
     */
    @FXML
    private void onEdit() {

        List<Task> selected = this.tasksTable.getSelectionModel().getSelectedItems();

        if (selected != null && selected.size() > 1) {
            this.onBulkEdit();
            return;
        }

        if (selected != null) {
            Task updated = TaskDialog.showDialog(selected.getFirst());
            if (updated != null) {
                this.taskService.update(updated);
                this.loadTasks();
            }
        }
    }

    /**
     * Обработка события нажатия на кнопку массового изменения задач.
     */
    private void onBulkEdit() {

        List<Task> selectedTasks = this.tasksTable.getSelectionModel().getSelectedItems();

        if (selectedTasks != null && !selectedTasks.isEmpty()) {
            BulkTaskEditDto bulkTaskEditData = BulkTaskDialog.showDialog();

            if (bulkTaskEditData != null) {
                this.taskService.massEdit(
                    selectedTasks,
                    bulkTaskEditData.getCategory(),
                    bulkTaskEditData.getPriority(),
                    bulkTaskEditData.getDeadline()
                );
            }
            this.loadTasks();
        }
    }

    /**
     * Обработка события нажатия на кнопку удаления задачи.
     */
    @FXML
    private void onDelete() {
        Task selected = this.tasksTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            this.tasks.remove(selected);
            this.taskService.delete(selected);
            this.loadTasks();
        }
    }

    /**
     * Сброс всех фильтров.
     */
    @FXML
    private void onClearFilters() {
        this.priorityFilter.setValue(null);
        this.categoryFilter.setValue(null);
        this.doneFilter.setSelected(false);
        this.importantFilter.setSelected(false);
        this.explanatoryFilter.setSelected(false);
        this.fromDateFilter.setValue(null);
        this.toDateFilter.setValue(null);
        this.applyFilters();
    }

    //endregion
}

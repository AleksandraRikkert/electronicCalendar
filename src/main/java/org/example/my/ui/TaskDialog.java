package org.example.my.ui;

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.example.my.ElectronicCalendarApp;
import org.example.my.models.Category;
import org.example.my.models.Task;
import org.example.my.services.AuthService;

import javax.annotation.Nullable;
import java.util.Arrays;

/**
 * Диалоговое окно задачи.
 */
public final class TaskDialog {
    //region Fields

    private static AuthService authService = ElectronicCalendarApp.injector.getInstance(AuthService.class);

    //endregion
    //region Public

    /**
     * Отображение диалогового окна.
     *
     * @param existing Текущая задача.
     *
     * @return Измененная или созданная задача.
     */
    public static Task showDialog(@Nullable Task existing) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новая задача" : "Редактировать задачу");

        ButtonType okButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, cancelButtonType);

        TextField titleField = new TextField(existing != null ? existing.getTitle() : "");
        TextArea descField = new TextArea(existing != null ? existing.getDescription() : "");
        Spinner<Number> prioritySpinner = new Spinner<>(1, 5, existing != null ? existing.getPriority() : 3);
        CheckBox importantCheck = new CheckBox("Важно");
        CheckBox doneCheck = new CheckBox("Выполнено");
        importantCheck.setSelected(existing != null && existing.isImportant());
        doneCheck.setSelected(existing != null && existing.isCompleted());
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().setAll(Arrays.stream(Category.values()).map(Category::getRussianName).toList());
        if (existing != null) categoryBox.setValue(existing.getCategory().getRussianName());

        DatePicker deadlineDate = new DatePicker(existing != null ? existing.getDeadline() : null);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);

        grid.add(new Label("Описание:"), 0, 1);
        grid.add(descField, 1, 1);

        grid.add(new Label("Приоритет:"), 0, 2);
        grid.add(prioritySpinner, 1, 2);

        grid.add(new Label("Дедлайн:"), 0, 3);
        grid.add(deadlineDate, 1, 3);

        grid.add(new Label("Категория:"), 0, 4);
        grid.add(categoryBox, 1, 4);
        grid.add(importantCheck, 1, 5);
        grid.add(doneCheck, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == okButtonType) {

                Task.TaskBuilder builder = existing == null ? Task.builder() : existing.toBuilder();

                return builder
                    .title(titleField.getText())
                    .user(authService.getCurrentUser().orElseThrow())
                    .priority(prioritySpinner.getValue().byteValue())
                    .description(descField.getText())
                    .deadline(deadlineDate.getValue())
                    .important(importantCheck.isSelected())
                    .category(Category.fromRussianName(categoryBox.getValue()))
                    .completed(doneCheck.isSelected())
                    .build();
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }
}

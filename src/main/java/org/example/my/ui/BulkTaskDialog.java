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
import org.example.my.dto.BulkTaskEditDto;
import org.example.my.models.Category;
import org.example.my.models.Task;
import org.example.my.services.AuthService;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * Диалоговое окно массового редактирования задачи.
 */
public final class BulkTaskDialog {
    //region Public

    /**
     * Отображение диалогового окна.
     *
     * @return данные для массового редактирования задач или {@code null}, если пользователь отменил действие.
     */
    public static BulkTaskEditDto showDialog() {
        Dialog<BulkTaskEditDto> dialog = new Dialog<>();
        dialog.setTitle("Редактировать задачи");

        ButtonType okButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, cancelButtonType);

        Spinner<Number> prioritySpinner = new Spinner<>(1, 5, 3);
        CheckBox priorityCheck = new CheckBox("Изменить приоритет");

        ComboBox<String> categoryBox = new ComboBox<>();
        CheckBox categoryCheck = new CheckBox("Изменить категорию");
        categoryBox.getItems().setAll(Arrays.stream(Category.values()).map(Category::getRussianName).toList());

        DatePicker deadlineDate = new DatePicker(null);
        CheckBox deadlineCheck = new CheckBox("Изменить дедлайн");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Приоритет:"), 0, 0);
        grid.add(prioritySpinner, 1, 0);
        grid.add(priorityCheck, 2, 0);

        grid.add(new Label("Дедлайн:"), 0, 1);
        grid.add(deadlineDate, 1, 1);
        grid.add(deadlineCheck, 2, 1);

        grid.add(new Label("Категория:"), 0, 2);
        grid.add(categoryBox, 1, 2);
        grid.add(categoryCheck, 2, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == okButtonType) {

                Category category = categoryCheck.isSelected() ? Category.fromRussianName(categoryBox.getValue()) : null;
                Byte priority = priorityCheck.isSelected() ? prioritySpinner.getValue().byteValue() : null;
                LocalDate deadline = deadlineCheck.isSelected() ? deadlineDate.getValue() : null;

                return BulkTaskEditDto.of(category, priority, deadline);
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }
}

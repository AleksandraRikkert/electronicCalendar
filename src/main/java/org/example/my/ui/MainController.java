package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

import static org.example.my.ElectronicCalendarApp.injector;

/**
 * Главный контроллер.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MainController {
    //region Fields

    @FXML private VBox sidebar;
    @FXML private StackPane contentArea;

    //endregion
    //region Public

    @FXML
    public void initialize() {
        this.addSidebarButton("Профиль", "fas-user-cog", "profile.fxml");
        this.addSidebarButton("Календарь", "fas-calendar-alt", "calendar.fxml");
        this.addSidebarButton("События", "fas-tasks", "events.fxml");
        this.addSidebarButton("Задачи", "fas-check-circle", "tasks.fxml");
        this.addSidebarButton("Статистика", "fas-chart-pie", "statistics.fxml");

        this.loadView("calendar.fxml");
    }

    //endregion
    //region Private

    /**
     * Добавление кнопки на боковую панель.
     *
     * @param text Текст для отображения на кнопке.
     * @param iconLiteral Стиль внешнего вида кнопки.
     * @param fxml Название файла JavaFX.
     */
    private void addSidebarButton(String text, String iconLiteral, String fxml) {
        Button button = new Button(text, new FontIcon(iconLiteral));
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> loadView(fxml));
        this.sidebar.getChildren().add(button);
        button.setVisible(true);
    }

    /**
     * Загрузка вида.
     *
     * @param fxml Название файла JavaFX.
     */
    private void loadView(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
            loader.setControllerFactory(injector::getInstance);
            Parent view = loader.load();

            this.contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки " + fxml, e);
        }
    }

    //endregion
}

package org.example.my.ui;

import com.google.inject.Injector;
import jakarta.inject.Inject;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

/**
 * Менеджер работы со сценами.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SceneManager {
    //region Fields

    private final Injector injector;
    private final Stage primaryStage;

    //endregion
    //region Public

    /**
     * Обрабатывает событие перехода на другую станицу.
     *
     * @param fxmlPath Путь до файла JavaFX.
     * @param title Заголовок окна.
     * @param width Ширина окна.
     * @param height Высота окна.
     */
    public void switchTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlPath));
            loader.setControllerFactory(this.injector::getInstance);
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void switchTo(String fxmlPath) {
        this.switchTo(fxmlPath, null, 600, 400);
    }

    //endregion
}

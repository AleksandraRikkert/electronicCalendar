package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import org.example.my.ElectronicCalendarApp;
import org.example.my.models.User;
import org.example.my.services.AuthService;

import java.io.IOException;

/**
 * Контроллер для управления аутентификацией пользователей.
 */
@RequiredArgsConstructor(onConstructor_ =  @Inject)
public class LoginController {
    //region Fields

    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService;
    private final SceneManager sceneManager;

    //endregion
    //region Private

    /**
     * Авторизация пользователя.
     */
    @FXML
    private void onLogin() {
        String username = this.userNameField.getText();
        String password = this.passwordField.getText();

        User user;
        try {
            user = this.authService.login(username, password);
        } catch (IllegalArgumentException e) {
            this.errorLabel.setText("Неверное имя пользователя или пароль!");
            return;
        }

        this.sceneManager.switchTo("main.fxml", "Электронный календарь", 1200, 800);
    }

    /**
     * Регистрация пользователя.
     */
    @FXML
    private void onRegister() {
        try {
            Stage stage = (Stage) this.userNameField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            loader.setControllerFactory(c -> ElectronicCalendarApp.injector.getInstance(c)); // Guice создаст RegisterController
            Parent root = loader.load();
            stage.setScene(new Scene(root, 400, 300));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки экрана регистрации", e);
        }
    }

    //endregion
}

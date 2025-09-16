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
 * Контроллер регистрации.
 */
@RequiredArgsConstructor(onConstructor_ =  @Inject)
public class RegisterController {
    //region Fields

    @FXML private TextField userNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    private final AuthService authService;
    private final SceneManager sceneManager;

    //endregion
    //region Private

    /**
     * Обработка события нажатия кнопки "регистрация".
     */
    @FXML
    private void onRegister() {
        String username = this.userNameField.getText();
        String email = this.emailField.getText();
        String password = this.passwordField.getText();
        String confirm = this.confirmPasswordField.getText();

        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            this.errorLabel.setText("Все поля обязательны");
            return;
        }

        if (!password.equals(confirm)) {
            this.errorLabel.setText("Пароли не совпадают");
            return;
        }

        try {
            User user = this.authService.register(username, email, password);
            this.authService.login(username, password);

            this.sceneManager.switchTo("main.fxml", "Электронный календарь", 800, 600);
        } catch (Exception e) {
            this.errorLabel.setText(e.getMessage());
        }
    }

    /**
     * Обработка события нажатия кнопки "назад".
     */
    @FXML
    private void onBack() {
        this.sceneManager.switchTo("login.fxml", "Вход", 400, 200);
    }

    //endregion
}

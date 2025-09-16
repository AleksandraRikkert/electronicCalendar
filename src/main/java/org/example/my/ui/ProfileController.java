package org.example.my.ui;

import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import org.example.my.models.User;
import org.example.my.services.AuthService;
import org.example.my.services.UserService;

@RequiredArgsConstructor(onConstructor_ =  @Inject)
public class ProfileController {
    //region Fields

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    private User currentUser;

    private final UserService userService;
    private final AuthService authService;

    //endregion
    //region Public

    @FXML
    public void initialize() {
       this.setUser(this.authService.getCurrentUser().orElseThrow());
    }

    //endregion
    //region Private

    /**
     * Устанавливает текущего пользователя.
     *
     * @param user Текущий пользователь.
     */
    private void setUser(User user) {
        this.currentUser = user;
        this.usernameField.setText(user.getUserName());
        this.emailField.setText(user.getEmail());
    }

    /**
     * Обновление информации пользователя.
     */
    @FXML
    private void onSave() {
        String username = this.usernameField.getText();
        String email = this.emailField.getText();
        String password = this.passwordField.getText();
        String confirm = this.confirmPasswordField.getText();

        if (!password.isEmpty() && !password.equals(confirm)) {
            System.err.println("Пароли не совпадают!");
            return;
        }

        User updatedUser;
        if (password.isEmpty()) {

            updatedUser = this.userService.updatePersonalData(this.currentUser, username, email);
        } else {

            updatedUser = this.userService.updatePersonalDataWithPassword(this.currentUser, username, password, email);
        }

        this.setUser(updatedUser);
    }

    /**
     * Действие по нажатию кнопки "отмена".
     */
    @FXML
    private void onCancel() {
        Stage stage = (Stage) this.usernameField.getScene().getWindow();
        stage.close();
    }

    //endregion
}

package org.example.my;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.stage.Stage;
import org.example.my.config.AppModule;
import org.example.my.services.NotificationService;
import org.example.my.ui.SceneManager;


public class ElectronicCalendarApp extends Application {
    //region Fields

    public static Injector injector;

    //endregion
    //region Public static

    public static void main(String[] args) {
        launch(args);
    }

    //endregion
    //region Public

    @Override
    public void start(Stage primaryStage) {
        injector = Guice.createInjector(new AppModule(primaryStage));
        SceneManager sceneManager = injector.getInstance(SceneManager.class);
        NotificationService notificationService = injector.getInstance(NotificationService.class);
        notificationService.start();
        primaryStage.setOnCloseRequest(event -> notificationService.stop());
        sceneManager.switchTo("login.fxml", "Электронный календарь - Вход", 400, 200);
    }

    @Override
    public void stop() throws Exception {
        System.out.println("Приложение закрыто");
    }

    //endregion
}

package org.example.my.config;

import com.google.inject.AbstractModule;
import javafx.stage.Stage;
import lombok.AllArgsConstructor;
import org.example.my.repository.EventRepository;
import org.example.my.repository.TaskRepository;
import org.example.my.repository.UserRepository;
import org.example.my.services.EventService;
import org.example.my.services.NotificationService;
import org.example.my.services.TaskService;
import org.example.my.services.UserService;
import org.example.my.ui.SceneManager;
import org.hibernate.SessionFactory;

/**
 * Модуль конфигурации для Guice.
 */
@AllArgsConstructor
public class AppModule extends AbstractModule {
    //region Fields

    private final Stage primaryStage;

    //endregion
    //region Protected

    @Override
    protected void configure() {
        this.bind(SessionFactory.class).toInstance(HibernateUtill.getSessionFactory());
        this.bind(UserRepository.class);
        this.bind(EventRepository.class);
        this.bind(TaskRepository.class);
        this.bind(UserService.class);
        this.bind(EventService.class);
        this.bind(TaskService.class);
        this.bind(Stage.class).toInstance(primaryStage);
        this.bind(SceneManager.class).asEagerSingleton();
        this.bind(NotificationService.class);
    }

    //endregion
}

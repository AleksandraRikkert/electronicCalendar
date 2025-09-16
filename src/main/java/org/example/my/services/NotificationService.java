package org.example.my.services;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import dorkbox.notify.Notify;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;
import org.example.my.models.Event;
import org.example.my.models.User;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NotificationService {
    //region Fields

    private final ScheduledExecutorService executorService =
        Executors.newSingleThreadScheduledExecutor(
            new ThreadFactoryBuilder()
                .setNameFormat("NotificationService-%d")
                .setDaemon(true)
                .build()
        );

    private final AuthService authService;

    private final EventService eventService;

    //endregion
    //region Public

    /**
     * Выполняет запуск потока.
     */
    public void start() {
        this.executorService.scheduleAtFixedRate(this::checkAndNotify, 0, 1, TimeUnit.MINUTES);
    }

    /**
     * Останавливает поток.
     */
    public void stop() {
        this.executorService.shutdownNow();
    }

    //endregion
    //region Private

    /**
     * Отправляет напоминание пользователю.
     */
    private void checkAndNotify() {

        Optional<User> currentUser = this.authService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return;
        }

        List<Event> events = this.eventService.getReadyForNotification(currentUser.get());
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Event event : events) {
            Notify.Companion.create()
                .title("Напоминание о событии")
                .text(
                    String.format(
                        "Событие '%s' начнется '%s",
                        event.getTitle(),
                        dtf.format(event.getStartTime().atZone(ZoneId.systemDefault()))
                    )
                )
                .hideAfter(5_000)
                .position(dorkbox.notify.Position.BOTTOM_RIGHT)
                .showWarning();
            this.eventService.update(event.markNotified());
        }
    }

    //endregion
}

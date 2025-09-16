package org.example.my.services;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.dto.StatisticsDto;
import org.example.my.models.Category;
import org.example.my.models.Event;
import org.example.my.models.User;
import org.example.my.repository.EventRepository;

import java.time.Instant;
import java.util.List;

/**
 * Сервис для работы с событиями.
 */
@Singleton
public class EventService extends AbstractModelService<Event, EventRepository> {
    //region Constructors


    @Inject
    public EventService(EventRepository repository) {
        super(Event.class, repository);
    }

    //endregion
    //region Public

    /**
     * Массовое редактирование нескольких событий.
     *
     * @param events Список событий для редактирования.
     * @param category Категория события.
     * @param startTime Время начала события.
     * @param endTime Время окончания события.
     *
     * @return Отредактированный список событий.
     */
    public List<Event> massEdit(List<Event> events,Category category, Instant startTime, Instant endTime) {
        return events.stream()
            .map(event -> this.repository
                .update(event.toBuilder()
                    .category(category)
                    .startTime(startTime)
                    .endTime(endTime)
                    .build()
                )
            )
            .toList();
    }

    /**
     * Возвращает список событий по заданной категории.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param category Категория события.
     *
     * @return Список событий по заданной категории.
     */
    public List<Event> getByCategory(User user, Category category) {
        return this.repository.findByCategory(user, category);
    }

    /**
     * Возвращает список событий по важности.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param important Важность события.
     *
     * @return Список событий по важности.
     */
    public List<Event> getByImportant(User user, Boolean important) {
        return this.repository.findByImportant(user, important);
    }

    /**
     * Возвращает список событий по заданному времени начала события.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param startTime Время начала события.
     *
     * @return Список событий по заданному времени начала события
     */
    public List<Event> getByStartTime(User user, Instant startTime) {
        return this.repository.findByStartTime(user, startTime);
    }

    /**
     * Возвращает список событий по заданному времени окончания события.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param endTime Время окончания события.
     *
     * @return Список событий по заданному времени окончания события.
     */
    public List<Event> getByEndTime(User user, Instant endTime) {
        return this.repository.findByEndTime(user, endTime);
    }

    /**
     * Возвращает статистику проведенных событий за заданный период.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param startDate Дата начала периода.
     * @param endDate Дата окончания периода.
     *
     * @return Статистика проведенных событий за заданный период.
     */
    public StatisticsDto getStatistics(User user, Instant startDate, Instant endDate) {
        List<Event> events = this.repository.findByPeriod(user, startDate, endDate);
        int countCompleted = (int) events.stream().filter(Event::isCompleted).count();
        return StatisticsDto.of(events.size(), countCompleted);
    }

    /**
     * Возвращает список событий, готовых для уведомления.
     *
     * @param user Пользователь, которому принадлежат события.
     *
     * @return Список событий, готовых для уведомления.
     */
    public List<Event> getReadyForNotification(User user) {
        return this.repository.findReadyForNotification(user);
    }

    /**
     * Возвращает список событий по заданному периоду.
     *
     * @param user Пользователь, которому принадлежат события.
     * @param startDate Дата начала периода.
     * @param endDate Дата окончания периода.
     *
     * @return Список событий по заданному периоду.
     */
    public List<Event> getByPeriod(User user, Instant startDate, Instant endDate) {
        return this.repository.findByPeriod(user, startDate, endDate);
    }

    /**
     * Находит все события пользователя.
     *
     * @param user Текущий пользователь.
     *
     * @return Список всех событий пользователя.
     */
    public List<Event> getAllByUser(User user) {
        return this.repository.findAllByUser(user);
    }

    //endregion
}

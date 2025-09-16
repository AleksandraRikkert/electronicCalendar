package org.example.my.services;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.example.my.dto.StatisticsDto;
import org.example.my.models.Category;
import org.example.my.models.Event;
import org.example.my.models.Task;
import org.example.my.models.User;
import org.example.my.repository.TaskRepository;

import javax.annotation.Nullable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Сервис для работы с задачами.
 */
@Singleton
public class TaskService extends AbstractModelService<Task, TaskRepository> {
    //region Constructors


    @Inject
    public TaskService(TaskRepository repository) {
        super(Task.class, repository);
    }
    //endregion
    //region Public

    /**
     * Обновляет приоритет задачи.
     *
     * @param task Задача для обновления.
     * @param priority Новый приоритет задачи.
     *
     * @return Обновленная задача.
     */
    public Task updatePriority(Task task, byte priority) {
        return this.repository.update(task.updatePriority(priority));
    }

    /**
     * Обновляет дедлайн задачи.
     *
     * @param task Задача для обновления.
     * @param deadline Новый дедлайн.
     *
     * @return Обновленная задача.
     */
    public Task updateDeadline(Task task, LocalDate deadline) {
        return this.repository.update(task.updateDeadline(deadline));
    }

    /**
     * Обновление статуса выполнения задачи.
     *
     * @param task Задача для обновления.
     * @param completed Новый статус выполнения.
     *
     * @return Обновленная задача.
     */
    public Task updateCompleted(Task task, boolean completed) {
        return this.repository.update(task.updateCompleted(completed));
    }

    /**
     * Возвращает список просроченных задач.
     *
     * @param user Пользователь, которому принадлежат задачи.
     *
     * @return Список просроченных задач.
     */
    public List<Task> getOverdueTasks(User user) {
        return this.repository.findOverdueTasks(user);
    }

    /**
     * Возвращает список задач по заданному периоду.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param start Дата начала периода.
     * @param end Дата окончания периода.
     *
     * @return Список задач по заданному периоду.
     */
    public List<Task> getByPeriod(User user, LocalDate start, LocalDate end) {
        return this.repository.findByPeriod(user, start, end);
    }

    /**
     * Возвращает список задач по заданному приоритету.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param priority Приоритет задачи.
     *
     * @return Список задач по заданному приоритету.
     */
    public List<Task> getByPriority(User user, byte priority) {
        return this.repository.findByPriority(user, priority);
    }

    /**
     * Возвращает список выполненных задач.
     *
     * @param user Пользователь, которому принадлежат задачи.
     *
     * @return Список выполненных задач.
     */
    public List<Task> getCompleted(User user) {
        return this.repository.findCompleted(user);
    }

    /**
     * Возвращает список невыполненных задач.
     *
     * @param user Пользователь, которому принадлежат задачи.
     *
     * @return Список невыполненных задач.
     */
    public List<Task> getNotCompleted(User user) {
        return this.repository.findNotCompleted(user);
    }

    /**
     * Массовое редактирование нескольких задач.
     *
     * @param tasks Список задач для редактирования.
     * @param category Категория задачи.
     * @param priority Приоритет задачи.
     * @param deadline Дедлайн задачи.
     *
     * @return Список отредактированных задач.
     */
    public List<Task> massEdit(
        List<Task> tasks,
        @Nullable Category category,
        @Nullable Byte priority,
        @Nullable LocalDate deadline
    ) {
        List<Task> updatedTask =  tasks.stream()
            .map(task -> {
                if (category != null) task = task.updateCategory(category);
                if (priority != null) task = task.updatePriority(priority);
                if (deadline != null)  task = task.updateDeadline(deadline);
                return task;
            })
            .toList();

        return this.repository.updateAll(updatedTask);
    }

    /**
     * Возвращает список задач по заданной категории.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param category Категория задачи.
     *
     * @return Список задач по заданной категории.
     */
    public List<Task> getByCategory(User user, Category category) {
        return this.repository.findByCategory(user, category);
    }

    /**
     * Возвращает список задач по важности.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param important Важность задачи.
     *
     * @return Список задач по важности.
     */
    public List<Task> getByImportant(User user, Boolean important) {
        return  this.repository.findByImportant(user, important);
    }

    /**
     * Возвращает статистику завершенных задач за заданный период.
     *
     * @param user Пользователь, которому принадлежат задачи.
     * @param startDate Дата начала периода.
     * @param endDate Дата окончания периода.
     *
     * @return Статистика завершенных задач за заданный период.
     */
    public StatisticsDto getStatistics(User user, LocalDate startDate, LocalDate endDate) {
        List<Task> tasks = this.getByPeriod(user, startDate, endDate);
        int countCompleted = (int)tasks.stream().filter(Task::isCompleted).count();
        return StatisticsDto.of(tasks.size(), countCompleted);
    }

    /**
     * Находит все задачи пользователя.
     *
     * @param user Текущий пользователь.
     *
     * @return Список всех задач пользователя.
     */
    public List<Task> getAllByUser(User user) {
        return this.repository.findAllByUser(user);
    }

    //endregion
}

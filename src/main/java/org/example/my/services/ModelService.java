package org.example.my.services;

import org.example.my.models.BaseModel;

import java.util.List;
import java.util.Optional;

/**
 * Интерфейс сервиса моделей.
 */
public interface ModelService<M extends BaseModel> {
    //region Public

    /**
     * Создаёт новую модель.
     *
     * @param model Модель для создания.
     *
     * @return Созданная модель.
     */
    M create(M model);

    /**
     * Возвращает модель по её ID или пустоту, если модель не найдена.
     *
     * @param id ID модели.
     *
     * @return Найденная модель или пустота.
     */
    Optional<M> getByIdOrEmpty(Long id);


    /**
     * Возвращает модель по её ID.
     *
     * @param id ID модели.
     *
     * @return Найденная модель.
     *
     * @throws IllegalStateException Если модель не была найдена.
     */
    M get(Long id);

    /**
     * Возвращает список моделей по заданным ID.
     *
     * @param ids Список ID моделей.
     *
     * @return Список найденных моделей.
     */
    List<M> get(List<Long> ids);

    /**
     * Возвращает список всех существующих моделей.
     *
     * @return Список всех существующих моделей.
     */
    List<M> getAll();

    /**
     * Обновляет модель.
     *
     * @param model Модель для обновления.
     *
     * @return Обновлённая модель.
     */
    M update(M model);

    /**
     * Массовое обновление нескольких моделей.
     *
     * @param models Список моделей для обновления.
     *
     * @return Список обновлённых моделей.
     */
    List<M> updateAll(List<M> models);

    /**
     * Удаляет модель по её ID.
     *
     * @param id ID модели.
     */
    void deleteById(Long id);

    /**
     * Удаляет модель.
     *
     * @param model Модель.
     */
    void delete(M model);

    //endregion
}

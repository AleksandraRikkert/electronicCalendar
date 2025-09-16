package org.example.my.repository;

import org.example.my.models.BaseModel;

import java.util.List;
import java.util.Optional;

/**
 * Интерфейс для репозитория моделей.
 */
public interface ModelRepository<M extends BaseModel> {
    //region Public

    /**
     * Сохраняет модель в репозитории.
     *
     * @param model Модель для сохранения.
     */
    M save(M model);

    /**
     * Находит модель по её ID.
     *
     * @param id ID модели.
     *
     * @return Найденная модель.
     */
    Optional<M> findById(Long id);

    /**
     * Находит модели по списку их ID.
     *
     * @param ids Список ID моделей.
     *
     * @return Список найденных моделей.
     */
    List<M> findByIds(List<Long> ids);

    /**
     * Находит все модели в репозитории.
     *
     * @return Список всех моделей.
     */
    List<M> findAll();

    /**
     * Обновляет заданную.
     *
     * @param updatedModel Модель с обновлёнными данными
     *
     * @return Обновлённая модель
     */
    M update(M updatedModel);

    /**
     * Обновляет список моделей.
     *
     * @param models Список моделей для обновления.
     *
     * @return Список обновлённых моделей.
     */
    List<M> updateAll(List<M> models);

    /**
     * Удаляет модель из репозитория по её ID.
     *
     * @param id ID модели для удаления.
     */
    void deleteById(Long id);

    /**
     * Удаляет заданную модель.
     *
     * @param model Модель для удаления.
     */
    void delete(M model);

    //endregion
}

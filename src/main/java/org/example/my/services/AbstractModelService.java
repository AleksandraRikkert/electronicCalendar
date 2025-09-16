package org.example.my.services;

import jakarta.inject.Inject;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.example.my.models.BaseModel;
import org.example.my.repository.ModelRepository;

import java.util.List;
import java.util.Optional;

/**
 * Абстрактный сервис для моделей.
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED, onConstructor_ = @Inject)
public class AbstractModelService<M extends BaseModel, R extends ModelRepository<M>> implements ModelService<M> {
    //region Fields

    /**
     * Класс модели.
     */
    private final Class<M> modelClass;

    /**
     * Репозиторий модели.
     */
    protected final R repository;

    //endregion
    //region Public


    @Override
    public M create(M model) {

        return this.repository.save(model);
    }

    @Override
    public Optional<M> getByIdOrEmpty(Long id) {
        return this.repository.findById(id);
    }

    @Override
    public M get(Long id) {
        return this.repository.findById(id).orElseThrow(
            () -> new IllegalStateException(
                String.format("%s with ID '%s' not found", this.modelClass.getSimpleName(), id)
            )
        );
    }

    @Override
    public M update(M model) {
        return this.repository.update(model);
    }

    @Override
    public List<M> updateAll(List<M> models) {
        return this.repository.updateAll(models);
    }

    @Override
    public List<M> get(List<Long> ids) {
        return this.repository.findByIds(ids);
    }

    @Override
    public List<M> getAll() {
        return this.repository.findAll();
    }

    @Override
    public void deleteById(Long id) {
        this.repository.deleteById(id);
    }

    @Override
    public void delete(M model) {
        this.repository.delete(model);
    }

    //endregion
}

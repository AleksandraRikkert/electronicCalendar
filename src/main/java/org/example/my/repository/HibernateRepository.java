package org.example.my.repository;

import jakarta.inject.Inject;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.example.my.models.BaseModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Абстрактный класс для репозиториев, использующих Hibernate.
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED, onConstructor_ = @Inject)
public abstract class HibernateRepository<M extends BaseModel> implements ModelRepository<M> {
    //region Fields

    private final Class<M> modelClass;

    protected final SessionFactory sessionFactory;

    //region Public

    @Override
    public M save(M model) {
        M insertedModel = (M) model.toBuilder()
            .createdDate(Optional.ofNullable(model.getCreatedDate()).orElse(Instant.now()))
            .version(1L)
            .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(insertedModel);
            transaction.commit();
        }
        return insertedModel;
    }

    @Override
    public Optional<M> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.find(this.modelClass, id));
        }
    }

    @Override
    public List<M> findByIds(List<Long> ids) {
        try (Session session = sessionFactory.openSession()) {
            return session
                .createQuery(
                    String.format("FROM %s m " + " WHERE m.id IN :ids", this.modelClass.getSimpleName()),
                    this.modelClass
                )
                .setParameter("ids", ids)
                .list();
        }
    }

    @Override
    public List<M> findAll() {

        try (Session session = sessionFactory.openSession()) {

            return session
                .createQuery("FROM " + this.modelClass.getSimpleName(), this.modelClass)
                .list();
        }
    }

    @Override
    public M update(M updatedModel) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            M result = session.merge(updatedModel);
            transaction.commit();
            return result;
        }
    }

    @Override
    public List<M> updateAll(List<M> models) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            List<M> result = models.stream().map(session::merge).toList();
            transaction.commit();
            return result;
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            this.findById(id).ifPresent(session::remove);
            transaction.commit();
        }
    }

    @Override
    public void delete(M model) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.remove(model);
            transaction.commit();
        }
    }

    //endregion
}

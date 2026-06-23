package org.example.db;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public abstract class BaseRepository<T, ID extends Serializable> {

    private final SessionFactory sessionFactory;
    private final Class<T> entityClass;

    protected BaseRepository(SessionFactory sessionFactory, Class<T> entityClass) {
        this.sessionFactory = sessionFactory;
        this.entityClass = entityClass;
    }

    protected Session session() {
        return sessionFactory.getCurrentSession();
    }

    protected final Class<T> getEntityClass() {
        return entityClass;
    }

    public T save(T entity) {
        session().persist(entity);
        return entity;
    }

    @SuppressWarnings("unchecked")
    public T merge(T entity) {
        return (T) session().merge(entity);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(session().get(entityClass, id));
    }

    public List<T> findAll() {
        return session()
                .createQuery("FROM " + entityClass.getSimpleName(), entityClass)
                .list();
    }

    public void delete(T entity) {
        session().remove(entity);
    }

    public void flush() {
        session().flush();
    }

    public void clear() {
        session().clear();
    }

    public boolean exists(ID id) {
        return findById(id).isPresent();
    }
}




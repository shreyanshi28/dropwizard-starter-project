package org.example.db;

import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;

public abstract class AdvancedRepository<T, ID extends java.io.Serializable> extends BaseRepository<T, ID> {

    protected AdvancedRepository(SessionFactory sessionFactory, Class<T> clazz) {
        super(sessionFactory, clazz);
    }

    protected List<T> list(String hql, Object... params) {
        Query<T> query = session().createQuery(hql, getEntityClass());
        bind(query, params);
        return query.list();
    }

    protected T unique(String hql, Object... params) {
        Query<T> query = session().createQuery(hql, getEntityClass());
        bind(query, params);
        return query.uniqueResult();
    }

    private void bind(Query<?> query, Object... params) {
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i + 1, params[i]);
        }
    }

}




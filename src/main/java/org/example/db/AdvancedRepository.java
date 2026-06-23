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

    protected PageResult<T> page(String hql, String countHql, PageRequest pageRequest, Object... params) {
        Query<T> query = session().createQuery(hql, getEntityClass());
        bind(query, params);
        query.setFirstResult((pageRequest.getPage() - 1) * pageRequest.getSize());
        query.setMaxResults(pageRequest.getSize());

        Query<Long> countQuery = session().createQuery(countHql, Long.class);
        bind(countQuery, params);

        return new PageResult<>(
                query.list(),
                countQuery.uniqueResult(),
                pageRequest.getPage(),
                pageRequest.getSize());
    }

    private void bind(Query<?> query, Object... params) {
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i + 1, params[i]);
        }
    }

}




package org.example.db;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class HibernateUtil {

    private HibernateUtil() {}

    public static SessionFactory buildSessionFactory(DataSource ds, Class<?>... entities) {
        Configuration cfg = new Configuration();

        // Basic settings
        Properties props = new Properties();
        props.put("hibernate.dialect", resolveDialect(ds));
        props.put("hibernate.hbm2ddl.auto", "update");
        props.put("hibernate.show_sql", "false");
        props.put("hibernate.format_sql", "false");
        // enable getCurrentSession() behaviour
        props.put("hibernate.current_session_context_class", "thread");
        // use provided DataSource
        props.put("hibernate.connection.datasource", ds);

        cfg.setProperties(props);

        if (entities != null) {
            for (Class<?> e : entities) cfg.addAnnotatedClass(e);
        }

        return cfg.buildSessionFactory();
    }

    private static String resolveDialect(DataSource ds) {
        try (Connection connection = ds.getConnection()) {
            String jdbcUrl = connection.getMetaData().getURL();

            if (jdbcUrl != null && jdbcUrl.startsWith("jdbc:h2:")) {
                return "org.hibernate.dialect.H2Dialect";
            }

            return "org.hibernate.dialect.MariaDBDialect";
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to resolve Hibernate dialect from DataSource", e);
        }
    }
}



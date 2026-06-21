package org.example.db;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MariaDbCommands {

    private final DataSource dataSource;

    public MariaDbCommands(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> SqlResult<T> execute(
            String sql,
            RowMapper<T> mapper,
            Object... params) {

        try (Connection connection =
                     dataSource.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            bind(statement, params);

            boolean hasResultSet =
                    statement.execute();

            if (hasResultSet) {

                List<T> rows =
                        new ArrayList<>();

                try (ResultSet rs =
                             statement.getResultSet()) {

                    while (rs.next()) {
                        rows.add(
                                mapper.map(rs));
                    }
                }

                return new SqlResult<>(
                        rows,
                        0,
                        null);
            }

            Long generatedId = null;

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    generatedId =
                            keys.getLong(1);
                }
            }

            return new SqlResult<>(
                    null,
                    statement.getUpdateCount(),
                    generatedId);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Failed executing SQL",
                    e);
        }
    }

    private void bind(
            PreparedStatement statement,
            Object... params)
            throws SQLException {

        if (params == null) {
            return;
        }

        for (int i = 0; i < params.length; i++) {

            statement.setObject(
                    i + 1,
                    params[i]);
        }
    }
}
package org.example.user;

import org.example.db.MariaDbCommands;
import org.example.db.SqlResult;

import java.util.List;

public class UserRepository {

    private final MariaDbCommands db;

    public UserRepository(
            MariaDbCommands db) {

        this.db = db;
    }

    public User findById(Long userId) {

        SqlResult<User> result =
                db.execute(
                        """
                        SELECT *
                        FROM users
                        WHERE id = ?
                        """,
                        User.MAPPER,
                        userId);

        return result.firstRow();
    }

    public List<User> findAll() {

        return db.execute(
                        """
                        SELECT *
                        FROM users
                        """,
                        User.MAPPER)
                .getRows();
    }

    public Long create(
            String name,
            String email,
            Integer age) {

        return db.execute(
                        """
                        INSERT INTO users(
                            name,
                            email,
                            age
                        )
                        VALUES(
                            ?,
                            ?,
                            ?
                        )
                        """,
                        User.MAPPER,
                        name,
                        email,
                        age)
                .getGeneratedId();
    }

    public int updateEmail(
            Long userId,
            String email) {

        return db.execute(
                        """
                        UPDATE users
                        SET email = ?
                        WHERE id = ?
                        """,
                        User.MAPPER,
                        email,
                        userId)
                .getRowsAffected();
    }

    public int delete(
            Long userId) {

        return db.execute(
                        """
                        DELETE
                        FROM users
                        WHERE id = ?
                        """,
                        User.MAPPER,
                        userId)
                .getRowsAffected();
    }
}
package org.example.user;

import org.example.db.RowMapper;

public class User {

    private final Long id;
    private final String name;
    private final String email;
    private final Integer age;

    public User(
            Long id,
            String name,
            String email,
            Integer age) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Integer getAge() {
        return age;
    }

    public static final RowMapper<User> MAPPER =
            rs -> new User(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getInt("age")
            );
}
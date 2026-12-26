
package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class UserService {

    public record User(
            int id,
            String name,
            String email,
            String status
    ) {}

    private static final Map<Integer, User> users =
            new LinkedHashMap<>();

    static {
        users.put(1, new User(
                1, "Alex", "alex@test.com", "active"
        ));

        users.put(2, new User(
                2, "Anna", "anna@test.com", "active"
        ));
    }

    public static synchronized User getUser(int id) {
        return users.get(id);
    }

    public static synchronized boolean updateUser(
            int id, String name, String email
    ) {
        User user = users.get(id);

        if (user == null) {
            return false;
        }

        users.put(id, new User(
                id, name, email, user.status()
        ));

        return true;
    }

    public static synchronized boolean updateStatus(
            int id, String status
    ) {
        User user = users.get(id);

        if (user == null) {
            return false;
        }

        users.put(id, new User(
                id, user.name(), user.email(), status
        ));

        return true;
    }

    public static synchronized int count() {
        return users.size();
    }
}

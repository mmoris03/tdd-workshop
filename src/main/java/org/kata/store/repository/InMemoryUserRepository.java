package org.kata.store.repository;

import org.kata.store.domain.User;

import java.util.HashMap;
import java.util.Map;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new HashMap<>();

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public boolean existsById(long id) {
        return users.containsKey(id);
    }
}

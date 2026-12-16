package org.kata.store.repository;

import org.kata.store.domain.User;

public class InMemoryUserRepository implements UserRepository {

    @Override
    public void save(User user) {
    }

    @Override
    public boolean existsById(long id) {
        return false;
    }
}

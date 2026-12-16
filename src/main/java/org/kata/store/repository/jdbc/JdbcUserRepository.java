package org.kata.store.repository.jdbc;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

public class JdbcUserRepository implements UserRepository {

    public JdbcUserRepository(String url, String user, String password) {
    }

    @Override
    public void save(User user) {
    }

    @Override
    public boolean existsById(long id) {
        return false;
    }
}

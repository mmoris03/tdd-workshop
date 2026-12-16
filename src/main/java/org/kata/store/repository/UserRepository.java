package org.kata.store.repository;

import org.kata.store.domain.User;

public interface UserRepository {

    void save(User user);

    boolean existsById(long id);
}

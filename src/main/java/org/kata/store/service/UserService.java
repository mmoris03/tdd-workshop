package org.kata.store.service;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

/**
 * Alta de usuarios: no se pueden dar de alta dos usuarios con el mismo id.
 */
public class UserService {

    private static final String DUPLICATED_USER_MESSAGE = "User with id %d already exists";

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(long id, String name, String surname) {
        ensureIdIsNotTaken(id);
        User user = new User(id, name, surname);
        userRepository.save(user);
        return user;
    }

    private void ensureIdIsNotTaken(long id) {
        if (userRepository.existsById(id)) {
            throw new UserAlreadyExistsException(DUPLICATED_USER_MESSAGE.formatted(id));
        }
    }
}

package org.kata.store.service;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(long id, String name, String surname) {
        if (userRepository.existsById(id)) {
            throw new UserAlreadyExistsException("User with id " + id + " already exists");
        }
        User user = new User(id, name, surname);
        userRepository.save(user);
        return user;
    }
}

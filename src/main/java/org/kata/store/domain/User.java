package org.kata.store.domain;

public record User(long id, String name, String surname) {

    public User {
        if (name == null || name.isBlank()) {
            throw new InvalidUserException("User name is required");
        }
        if (surname == null || surname.isBlank()) {
            throw new InvalidUserException("User surname is required");
        }
    }
}

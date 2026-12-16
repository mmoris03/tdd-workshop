package org.kata.store.domain;

/**
 * Usuario de la tienda. El nombre y los apellidos son obligatorios: ni nulos ni vacíos.
 */
public record User(long id, String name, String surname) {

    private static final String NAME_REQUIRED_MESSAGE = "User name is required";
    private static final String SURNAME_REQUIRED_MESSAGE = "User surname is required";

    public User {
        requireText(name, NAME_REQUIRED_MESSAGE);
        requireText(surname, SURNAME_REQUIRED_MESSAGE);
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidUserException(message);
        }
    }
}

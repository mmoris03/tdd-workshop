package org.kata.store.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    private static final long USER_ID = 1L;
    private static final String NAME = "Ana";
    private static final String SURNAME = "García Sánchez";

    @Test
    void shouldCreateUserWithIdNameAndSurname() {
        // Act
        User user = new User(USER_ID, NAME, SURNAME);

        // Assert
        assertAll(
                () -> assertEquals(USER_ID, user.id()),
                () -> assertEquals(NAME, user.name()),
                () -> assertEquals(SURNAME, user.surname())
        );
    }
}

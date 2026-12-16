package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldRejectMissingName(String missingName) {
        // Act
        InvalidUserException exception =
                assertThrows(InvalidUserException.class, () -> new User(USER_ID, missingName, SURNAME));

        // Assert
        assertEquals("User name is required", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldRejectMissingSurname(String missingSurname) {
        // Act
        InvalidUserException exception =
                assertThrows(InvalidUserException.class, () -> new User(USER_ID, NAME, missingSurname));

        // Assert
        assertEquals("User surname is required", exception.getMessage());
    }
}

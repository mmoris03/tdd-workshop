package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final long USER_ID = 1L;
    private static final String NAME = "Ana";
    private static final String SURNAME = "García Sánchez";

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    void shouldSaveNewUser() {
        // Arrange
        User expectedUser = new User(USER_ID, NAME, SURNAME);

        // Act
        userService.register(USER_ID, NAME, SURNAME);

        // Assert
        verify(userRepository).save(expectedUser);
    }

    @Test
    void shouldReturnTheRegisteredUser() {
        // Act
        User user = userService.register(USER_ID, NAME, SURNAME);

        // Assert
        assertEquals(new User(USER_ID, NAME, SURNAME), user);
    }
}

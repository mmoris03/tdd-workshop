package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.InvalidUserException;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void shouldRejectUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userService.register(USER_ID, NAME, SURNAME));

        // Assert
        assertEquals("User with id 1 already exists", exception.getMessage());
    }

    @Test
    void shouldNotSaveUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(USER_ID, NAME, SURNAME));

        // Assert
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveUserWithoutName() {
        // Act
        assertThrows(InvalidUserException.class, () -> userService.register(USER_ID, " ", SURNAME));

        // Assert
        verify(userRepository, never()).save(any());
    }
}

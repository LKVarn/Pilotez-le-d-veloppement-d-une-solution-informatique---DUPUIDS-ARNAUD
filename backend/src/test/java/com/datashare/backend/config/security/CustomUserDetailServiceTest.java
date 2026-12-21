
package com.datashare.backend.config.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.datashare.backend.Repository.UserRepository;
import com.datashare.backend.entities.User;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailServiceTest {

    private static final String EMAIL = "johndoe@mail.com";
    private static final String PASSWORD = "password123";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailService customUserDetailService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();

        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail(EMAIL);
        user.setPassword(PASSWORD);
    }

    @Test
    void testLoadUserByUsernameSuccess() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
            customUserDetailService.loadUserByUsername(EMAIL);

        // Assert
        assertNotNull(result);
        assertEquals(EMAIL, result.getUsername());
        assertEquals(PASSWORD, result.getPassword());

        verify(userRepository, times(1))
            .findByEmail(EMAIL);
    }

    @Test
    void testLoadUserByUsernameNotFound() {

        // Arrange
        String unknownEmail = "unknown@mail.com";

        when(userRepository.findByEmail(unknownEmail))
            .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> customUserDetailService.loadUserByUsername(unknownEmail)
        );

        assertEquals(
            "User Not Found with username: " + unknownEmail,
            exception.getMessage()
        );

        verify(userRepository, times(1))
            .findByEmail(unknownEmail);
    }

    @Test
    void testLoadUserByUsernameRepositoryCalledOnce() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        // Act
        customUserDetailService.loadUserByUsername(EMAIL);

        // Assert
        verify(userRepository, times(1))
            .findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }
}

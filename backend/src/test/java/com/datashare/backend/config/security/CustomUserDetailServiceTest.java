
package com.datashare.backend.config.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
        user.setEmail("johndoe@mail.com");
        user.setPassword("password123");
    }

    @Test
    void testLoadUserByUsernameSuccess() {

        // Arrange
        when(userRepository.findByEmail("johndoe@mail.com"))
            .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
            customUserDetailService.loadUserByUsername("johndoe");

        // Assert
        assertNotNull(result);
        assertEquals("johndoe", result.getUsername());
        assertEquals("password123", result.getPassword());

        verify(userRepository, times(1))
            .findByEmail("johndoe@mail.com");
    }

    @Test
    void testLoadUserByUsernameNotFound() {

        // Arrange
        when(userRepository.findByEmail("unknown"))
            .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> customUserDetailService.loadUserByUsername("unknown")
        );

        assertEquals(
            "User Not Found with username: unknown",
            exception.getMessage()
        );

        verify(userRepository, times(1))
            .findByEmail("unknown");
    }

    @Test
    void testLoadUserByUsernameRepositoryCalledOnce() {

        // Arrange
        when(userRepository.findByEmail("johndoe@mail.com"))
            .thenReturn(Optional.of(user));

        // Act
        customUserDetailService.loadUserByUsername("johndoe");

        // Assert
        verify(userRepository, times(1))
            .findByEmail("johndoe@mail.com");

        verifyNoMoreInteractions(userRepository);
    }
}

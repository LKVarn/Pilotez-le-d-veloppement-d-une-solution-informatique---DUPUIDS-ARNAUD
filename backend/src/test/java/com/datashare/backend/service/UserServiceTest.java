
package com.datashare.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.datashare.backend.Repository.UserRepository;
import com.datashare.backend.entities.User;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String EMAIL = "johndoe@mail.com";
    private static final String PASSWORD = "password123";
    private static final String HASHED_PASSWORD = "hashed-password";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private User buildUser(Long id, String email) {
        User user = new User();
        user.setId(id);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail(email);
        user.setPassword(HASHED_PASSWORD);
        return user;
    }

    // ---------------------------------------------------------------
    // createUser
    // ---------------------------------------------------------------

    @Test
    void createUser_shouldSaveAndReturnUser() {
        User user = buildUser(null, EMAIL);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertThat(result).isSameAs(user);
        verify(userRepository).save(user);
    }

    // ---------------------------------------------------------------
    // deleteUser
    // ---------------------------------------------------------------

    @Test
    void deleteUser_shouldDelete_whenUserExists() {
        User user = buildUser(1L, EMAIL);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void deleteUser_shouldThrowEntityNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(userRepository, never()).delete(any(User.class));
    }

    // ---------------------------------------------------------------
    // updateUser
    // ---------------------------------------------------------------

    @Test
    void updateUser_shouldUpdateFieldsAndSave_whenUserExists() {
        User user = buildUser(1L, EMAIL);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.updateUser(1L, "Jane", "Smith", "janesmith@mail.com");

        assertThat(user.getFirstName()).isEqualTo("Jane");
        assertThat(user.getLastName()).isEqualTo("Smith");
        assertThat(user.getEmail()).isEqualTo("janesmith@mail.com");

        verify(userRepository).save(user);
    }

    @Test
    void updateUser_shouldThrowEntityNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                userService.updateUser(99L, "Jane", "Smith", "janesmith@mail.com"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(userRepository, never()).save(any(User.class));
    }

    // ---------------------------------------------------------------
    // getUserByID / getUserByEmail
    // ---------------------------------------------------------------

    @Test
    void getUserByID_shouldReturnUser_whenUserExists() {
        User user = buildUser(1L, EMAIL);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThat(userService.getUserByID(1L)).isSameAs(user);
    }

    @Test
    void getUserByID_shouldThrowEntityNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByID(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getUserByEmail_shouldReturnUser_whenUserExists() {
        User user = buildUser(1L, EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThat(userService.getUserByEmail(EMAIL)).isSameAs(user);
    }

    @Test
    void getUserByEmail_shouldThrowEntityNotFound_whenUserDoesNotExist() {
        String unknownEmail = "ghost@mail.com";
        when(userRepository.findByEmail(unknownEmail)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail(unknownEmail))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(unknownEmail);
    }

    // ---------------------------------------------------------------
    // login
    // ---------------------------------------------------------------

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {
        User user = buildUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, HASHED_PASSWORD)).thenReturn(true);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("jwt-token");

        String token = userService.login(EMAIL, PASSWORD);

        assertThat(token).isEqualTo("jwt-token");

        ArgumentCaptor<UserDetails> captor =
                ArgumentCaptor.forClass(UserDetails.class);

        verify(jwtService).generateToken(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo(EMAIL);
    }

    @Test
    void login_shouldThrowBadCredentials_whenPasswordIsWrong() {
        User user = buildUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", HASHED_PASSWORD)).thenReturn(false);

        assertThatThrownBy(() -> userService.login(EMAIL, "wrong"))
                .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(jwtService);
    }

    @Test
    void login_shouldThrowBadCredentials_whenUserDoesNotExist() {
        String unknownEmail = "ghost@mail.com";
        when(userRepository.findByEmail(unknownEmail)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.login(unknownEmail, PASSWORD))
                .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void login_shouldThrowIllegalArgument_whenEmailIsNull() {
        assertThatThrownBy(() -> userService.login(null, PASSWORD))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void login_shouldThrowIllegalArgument_whenPasswordIsNull() {
        assertThatThrownBy(() -> userService.login(EMAIL, null))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    // ---------------------------------------------------------------
    // getCurrentUser
    // ---------------------------------------------------------------

    @Test
    void getCurrentUser_shouldReturnAuthenticatedUser() {
        User user = buildUser(1L, EMAIL);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(EMAIL, null)
        );

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThat(userService.getCurrentUser()).isSameAs(user);
    }

    @Test
    void getCurrentUser_shouldThrowEntityNotFound_whenUserDoesNotExist() {
        String unknownEmail = "ghost@mail.com";

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(unknownEmail, null)
        );

        when(userRepository.findByEmail(unknownEmail)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getCurrentUser())
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(unknownEmail);
    }

    // ---------------------------------------------------------------
    // getAllUsers
    // ---------------------------------------------------------------

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        List<User> users = List.of(
                buildUser(1L, "alice@mail.com"),
                buildUser(2L, "bob@mail.com")
        );

        when(userRepository.findAll()).thenReturn(users);

        assertThat(userService.getAllUsers())
                .containsExactlyElementsOf(users);
    }

    @Test
    void getAllUsers_shouldReturnEmptyList_whenNoUsers() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertThat(userService.getAllUsers()).isEmpty();
    }

    // ---------------------------------------------------------------
    // register
    // ---------------------------------------------------------------

    @Test
    void register_shouldEncodePasswordAndSave_whenEmailIsAvailable() {
        User user = buildUser(null, EMAIL);
        user.setPassword("plain-password");

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain-password"))
                .thenReturn("encoded-password");

        userService.register(user);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(captor.getValue().getPassword()).isEqualTo("encoded-password");
    }

    @Test
    void register_shouldThrowDataIntegrityViolation_whenEmailAlreadyExists() {
        User existing = buildUser(1L, EMAIL);
        User newUser = buildUser(null, EMAIL);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> userService.register(newUser))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(EMAIL);

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void register_shouldThrowIllegalArgument_whenUserIsNull() {
        assertThatThrownBy(() -> userService.register(null))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository, passwordEncoder);
    }
}
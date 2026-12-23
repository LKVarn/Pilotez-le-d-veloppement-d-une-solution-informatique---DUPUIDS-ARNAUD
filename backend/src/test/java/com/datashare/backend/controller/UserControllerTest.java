package com.datashare.backend.controller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import com.datashare.backend.dto.LoginRequestDTO;
import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;
import com.datashare.backend.mapper.UserDtoMapper;
import com.datashare.backend.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserDtoMapper userDtoMapper;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    @Test
    void register_renvoie201() {
        RegisterDTO dto = mock(RegisterDTO.class);
        User user = mock(User.class);
        when(userDtoMapper.toEntity(dto)).thenReturn(user);

        ResponseEntity<?> response = userController.register(dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(userService).register(user);
    }

    @Test
    void login_renvoieLeToken() {
        LoginRequestDTO dto = mock(LoginRequestDTO.class);
        when(dto.email()).thenReturn("a@b.fr");
        when(dto.password()).thenReturn("secret");
        when(userService.login("a@b.fr", "secret")).thenReturn("jwt");

        ResponseEntity<?> response = userController.login(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt", response.getBody());
    }

    @Test
    void getCurrentUser_renvoieLUtilisateurConnecte() {
        User user = mock(User.class);
        when(authentication.getName()).thenReturn("a@b.fr");
        when(userService.getUserByEmail("a@b.fr")).thenReturn(user);

        ResponseEntity<User> response = userController.getCurrentUser(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(user, response.getBody());
    }

    @Test
    void getUserById_renvoieLeDto() {
        User user = mock(User.class);
        RegisterDTO dto = mock(RegisterDTO.class);
        when(userService.getUserByID(1L)).thenReturn(user);
        when(userDtoMapper.toDTO(user)).thenReturn(dto);

        ResponseEntity<RegisterDTO> response = userController.getUserById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
    }

    @Test
    void updateUser_modifieEtRenvoieUnNouveauToken() {
        connecte(1L);
        RegisterDTO dto = mock(RegisterDTO.class);
        when(dto.firstName()).thenReturn("Jean");
        when(dto.lastName()).thenReturn("Dupont");
        when(dto.email()).thenReturn("a@b.fr");
        when(dto.password()).thenReturn("secret");
        when(userService.login("a@b.fr", "secret")).thenReturn("jwt");

        ResponseEntity<String> response = userController.updateUser(1L, dto, authentication);

        assertEquals("jwt", response.getBody());
        verify(userService).updateUser(1L, "Jean", "Dupont", "a@b.fr");
    }

    @Test
    void updateUser_refuseUnAutreCompte() {
        connecte(2L);
        RegisterDTO dto = mock(RegisterDTO.class);

        assertThrows(AccessDeniedException.class,
                () -> userController.updateUser(1L, dto, authentication));
        verify(userService, never()).updateUser(any(), any(), any(), any());
    }

    @Test
    void getAllUsers_renvoieLaListe() {
        List<User> users = List.of(mock(User.class));
        when(userService.getAllUsers()).thenReturn(users);

        ResponseEntity<List<User>> response = userController.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(users, response.getBody());
    }

    @Test
    void deleteUser_renvoie204() {
        connecte(1L);

        ResponseEntity<Void> response = userController.deleteUser(1L, authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_refuseUnAutreCompte() {
        connecte(2L);

        assertThrows(AccessDeniedException.class,
                () -> userController.deleteUser(1L, authentication));
        verify(userService, never()).deleteUser(any());
    }

    // Simule l'utilisateur connecté, avec l'identifiant donné
    private User connecte(Long id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        when(authentication.getName()).thenReturn("a@b.fr");
        when(userService.getUserByEmail("a@b.fr")).thenReturn(user);
        return user;
    }
}
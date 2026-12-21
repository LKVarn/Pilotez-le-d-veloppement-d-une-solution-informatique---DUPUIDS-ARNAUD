
package com.datashare.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.datashare.backend.dto.LoginRequestDTO;
import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;
import com.datashare.backend.exception.GlobalExceptionHandler;
import com.datashare.backend.mapper.UserDtoMapper;
import com.datashare.backend.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final String EMAIL = "johndoe@mail.com";
    private static final String PASSWORD = "password123";

    @Mock
    private UserService userService;

    @Mock
    private UserDtoMapper userDtoMapper;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Authentication authAs(String email) {
        return new UsernamePasswordAuthenticationToken(email, null);
    }

    private User buildUser(Long id, String email) {
        User user = new User();
        user.setId(id);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail(email);
        user.setPassword("hashed-password");
        return user;
    }

    // ---------------------------------------------------------------
    // POST /users/register
    // ---------------------------------------------------------------

    @Test
    void register_shouldReturn201_whenDataIsValid() throws Exception {
        RegisterDTO dto = new RegisterDTO(
                "John", "Doe", EMAIL, PASSWORD
        );

        User entity = buildUser(null, EMAIL);

        when(userDtoMapper.toEntity(dto)).thenReturn(entity);

        mockMvc.perform(post("/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(userService).register(entity);
    }

    @Test
    void register_shouldReturn400WithFieldErrors_whenDataIsInvalid()
            throws Exception {

        RegisterDTO dto = new RegisterDTO(
                "", "Doe", EMAIL, "short"
        );

        mockMvc.perform(post("/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/users/register"))
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.password")
                        .value("Le mot de passe doit contenir au minimum 8 caractères"));

        verifyNoInteractions(userService, userDtoMapper);
    }

    @Test
    void register_shouldReturn400_whenBodyIsMalformed() throws Exception {
        mockMvc.perform(post("/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ ceci n'est pas du json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Corps de requête invalide"));

        verifyNoInteractions(userService);
    }

    @Test
    void register_shouldReturn409_whenEmailAlreadyExists()
            throws Exception {

        RegisterDTO dto = new RegisterDTO(
                "John", "Doe", EMAIL, PASSWORD
        );

        User entity = buildUser(null, EMAIL);

        when(userDtoMapper.toEntity(dto)).thenReturn(entity);

        doThrow(new DataIntegrityViolationException("already exists"))
                .when(userService).register(entity);

        mockMvc.perform(post("/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Cette opération entre en conflit avec les données existantes"));
    }

    // ---------------------------------------------------------------
    // POST /users/login
    // ---------------------------------------------------------------

    @Test
    void login_shouldReturn200WithToken_whenCredentialsAreValid()
            throws Exception {

        LoginRequestDTO dto = new LoginRequestDTO(EMAIL, PASSWORD);

        when(userService.login(EMAIL, PASSWORD))
                .thenReturn("jwt-token");

        mockMvc.perform(post("/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("jwt-token"));

        verify(userService).login(EMAIL, PASSWORD);
    }

    @Test
    void login_shouldReturn401_whenCredentialsAreInvalid()
            throws Exception {

        String wrongPassword = "wrongpassword";

        LoginRequestDTO dto = new LoginRequestDTO(
                EMAIL,
                wrongPassword
        );

        when(userService.login(EMAIL, wrongPassword))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message")
                        .value("Identifiants incorrects"));

        verify(userService).login(EMAIL, wrongPassword);
    }

    @Test
    void login_shouldReturn400_whenFieldsAreBlank() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("", "");

        mockMvc.perform(post("/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        verifyNoInteractions(userService);
    }

    // ---------------------------------------------------------------
    // GET /users/me
    // ---------------------------------------------------------------

    @Test
    void getCurrentUser_shouldReturn200WithUser() throws Exception {
        when(userService.getUserByEmail(EMAIL))
                .thenReturn(buildUser(1L, EMAIL));

        mockMvc.perform(get("/users/me")
                .principal(authAs(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value(EMAIL));

        verify(userService).getUserByEmail(EMAIL);
    }

    @Test
    void getCurrentUser_shouldReturn404_whenUserDoesNotExist()
            throws Exception {

        String unknownEmail = "ghost@mail.com";

        when(userService.getUserByEmail(unknownEmail))
                .thenThrow(new EntityNotFoundException(
                        "User not found with email: " + unknownEmail
                ));

        mockMvc.perform(get("/users/me")
                .principal(authAs(unknownEmail)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(userService).getUserByEmail(unknownEmail);
    }

    // ---------------------------------------------------------------
    // PUT /users/{id}
    // ---------------------------------------------------------------

    @Test
    void updateUser_shouldReturn200WithNewToken_whenUpdatingOwnAccount()
            throws Exception {

        String newEmail = "janesmith@mail.com";

        RegisterDTO dto = new RegisterDTO(
                "Jane", "Smith", newEmail, PASSWORD
        );

        when(userService.getUserByEmail(EMAIL))
                .thenReturn(buildUser(1L, EMAIL));

        when(userService.login(newEmail, PASSWORD))
                .thenReturn("new-jwt-token");

        mockMvc.perform(put("/users/1")
                .principal(authAs(EMAIL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("new-jwt-token"));

        verify(userService).updateUser(
                1L, "Jane", "Smith", newEmail
        );

        verify(userService).login(newEmail, PASSWORD);
    }

    @Test
    void updateUser_shouldReturn403_whenUpdatingAnotherAccount()
            throws Exception {

        RegisterDTO dto = new RegisterDTO(
                "Jane", "Smith", "janesmith@mail.com", PASSWORD
        );

        when(userService.getUserByEmail(EMAIL))
                .thenReturn(buildUser(1L, EMAIL));

        mockMvc.perform(put("/users/2")
                .principal(authAs(EMAIL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(userService, never())
                .updateUser(any(), any(), any(), any());
    }

    @Test
    void updateUser_shouldReturn400_whenBodyIsInvalid()
            throws Exception {

        RegisterDTO dto = new RegisterDTO("", "", "", "");

        mockMvc.perform(put("/users/1")
                .principal(authAs(EMAIL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void updateUser_shouldReturn400_whenIdIsNotANumber()
            throws Exception {

        RegisterDTO dto = new RegisterDTO(
                "Jane", "Smith", "janesmith@mail.com", PASSWORD
        );

        mockMvc.perform(put("/users/abc")
                .principal(authAs(EMAIL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Paramètre invalide : id"));

        verifyNoInteractions(userService);
    }

    // ---------------------------------------------------------------
    // GET /users/list
    // ---------------------------------------------------------------

    @Test
    void getAllUsers_shouldReturn200WithList() throws Exception {
        when(userService.getAllUsers())
                .thenReturn(List.of(
                        buildUser(1L, "alice@mail.com"),
                        buildUser(2L, "bob@mail.com")
                ));

        mockMvc.perform(get("/users/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("alice@mail.com"))
                .andExpect(jsonPath("$[1].email").value("bob@mail.com"));
    }

    @Test
    void getAllUsers_shouldReturnEmptyList_whenNoUsers()
            throws Exception {

        when(userService.getAllUsers()).thenReturn(List.of());

        mockMvc.perform(get("/users/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ---------------------------------------------------------------
    // DELETE /users/{id}
    // ---------------------------------------------------------------

    @Test
    void deleteUser_shouldReturn204_whenDeletingOwnAccount()
            throws Exception {

        when(userService.getUserByEmail(EMAIL))
                .thenReturn(buildUser(1L, EMAIL));

        mockMvc.perform(delete("/users/1")
                .principal(authAs(EMAIL)))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_shouldReturn403_whenDeletingAnotherAccount()
            throws Exception {

        when(userService.getUserByEmail(EMAIL))
                .thenReturn(buildUser(1L, EMAIL));

        mockMvc.perform(delete("/users/2")
                .principal(authAs(EMAIL)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(userService, never()).deleteUser(any());
    }

    @Test
    void deleteUser_shouldReturn404_whenCurrentUserDoesNotExist()
            throws Exception {

        String unknownEmail = "ghost@mail.com";

        when(userService.getUserByEmail(unknownEmail))
                .thenThrow(new EntityNotFoundException(
                        "User not found with email: " + unknownEmail
                ));

        mockMvc.perform(delete("/users/1")
                .principal(authAs(unknownEmail)))
                .andExpect(status().isNotFound());

        verify(userService, never()).deleteUser(any());
    }
}
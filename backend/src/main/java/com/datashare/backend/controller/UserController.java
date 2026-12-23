package com.datashare.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datashare.backend.dto.LoginRequestDTO;
import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;
import com.datashare.backend.mapper.UserDtoMapper;
import com.datashare.backend.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserDtoMapper userDtoMapper;

    @PostMapping("/users/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(userDtoMapper.toEntity(registerDTO));
        log.info("Utilisateur enregistré");
        log.debug("Information détaillé de l'utilisateur: " + registerDTO.firstName() + registerDTO.lastName() + registerDTO.email());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
    
    @PostMapping("/users/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        String jwtToken = userService.login(loginRequestDTO.email(), loginRequestDTO.password());
        log.info("User correctly logged");
        log.debug("User logged: " + jwtToken + " " + loginRequestDTO.email());
        return ResponseEntity.ok(jwtToken);
    }

    @GetMapping("users/me")
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        log.info("Actual user found: " + authentication.getName());
        return ResponseEntity.ok(user);
    }
    
    @GetMapping("users/{id}")
    public ResponseEntity<RegisterDTO> getUserById(@PathVariable Long id) {
        User user = userService.getUserByID(id);
        return ResponseEntity.ok(userDtoMapper.toDTO(user));
    }

    @PutMapping("users/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody RegisterDTO registerDTO,
            Authentication authentication) {

        User currentUser = userService.getUserByEmail(authentication.getName());

        if (!currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Vous ne pouvez modifier que votre propre compte");
        }

        userService.updateUser(
                id,
                registerDTO.firstName(),
                registerDTO.lastName(),
                registerDTO.email());

        String jwtToken = userService.login(registerDTO.email(), registerDTO.password());
        log.info("The user: " + currentUser.getId() + " have been modified");
        return ResponseEntity.ok(jwtToken);
    }
    
 // Liste de tous les utilisateurs
    @GetMapping("users/list")
    public ResponseEntity<List<User>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        log.debug("{} utilisateur(s) récupéré(s)", users.size());

        return ResponseEntity.ok(users);
    }

    @DeleteMapping("users/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            Authentication authentication) {
        User currentUser = userService.getUserByEmail(authentication.getName());

        if (!currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Vous ne pouvez supprimer que votre propre compte");
        }

        userService.deleteUser(id);
        log.info("The user: {} {} has been deleted", authentication.getName(), currentUser.getId());

        return ResponseEntity.noContent().build();
    }

}
package com.datashare.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserDtoMapper userDtoMapper;

    // UserAlreadyExistsException (409) est levée dans userService.register
    @PostMapping("/user/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(userDtoMapper.toEntity(registerDTO));
        log.info("Utilisateur enregistré");
        log.debug("Information détaillé de l'utilisateur: " + registerDTO.firstName() + registerDTO.lastName() + registerDTO.username());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    // InvalidCredentialsException (401) est levée dans userService.login
    @PostMapping("/user/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        String jwtToken = userService.login(loginRequestDTO.username(), loginRequestDTO.password());
        log.info("User correctly logged");
        log.debug("User logged: " + jwtToken + " " + loginRequestDTO.username());
        return ResponseEntity.ok(jwtToken);
    }

    // UserNotFoundException (404) est levée dans userService.getUserByUsername
    @GetMapping("user/me")
    public ResponseEntity<User> getCurrentUser(
        @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        log.info("Actual user found: " + userDetails);
        return ResponseEntity.ok(user);
    }

    // UserNotFoundException (404) : userService.getUserByUsername / updateUser
    // UserAlreadyExistsException (409) : userService.updateUser si le login est déjà pris
    @PutMapping("user/{id}")
    public ResponseEntity<Void> updateUser(
        @PathVariable Long id,
        @Valid @RequestBody RegisterDTO registerDTO,
        @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = userService.getUserByUsername(userDetails.getUsername());

        if (!currentUser.getId().equals(id)) {
        	throw new AccessDeniedException("Vous ne pouvez modifier que votre propre compte");
        }

        userService.updateUser(
                id,
                registerDTO.firstName(),
                registerDTO.lastName(),
                registerDTO.username());

        log.info("The user: " + currentUser.getId() + " have been modified");
        return ResponseEntity.noContent().build();
    }

    // UserNotFoundException (404) : userService.getUserByUsername / deleteUser
    @DeleteMapping("user/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userService.getUserByUsername(userDetails.getUsername());

        if (!currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Vous ne pouvez supprimer que votre propre compte");
        }

        userService.deleteUser(id);
        log.info("The user: " + userDetails.getUsername() + currentUser.getId() + " have been deleted");

        return ResponseEntity.noContent().build();
    }

}
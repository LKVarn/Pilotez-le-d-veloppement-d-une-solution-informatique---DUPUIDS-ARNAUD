package com.datashare.backend.service;

import com.datashare.backend.entities.User;
import com.datashare.backend.Repository.UserRepository;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // #region CRUD
    // Créer un nouveau User
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // Supprimer un User a partir de l'ID
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        userRepository.delete(user);
    }

    // Modifier les informations d'un User
    public void updateUser(Long id, String firstname, String lastname, String username, String password) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Share not found with id: " + id));

        user.setFirstName(firstname);
        user.setLastName(lastname);
        user.setUsername(username);
        user.setPassword(password);

        userRepository.save(user);
    }

    // Récupérer un User à partir de son identifiant
    public User getUserByID(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Share not found with id: " + id));
    }
    // #endregion

    // Récupérer les informations de l'utilisateur connecté
    public User getCurrentUser() {

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + username));
    }

    // Récupérer la liste de tous les Users
    public List<User> getAllUsers() {
        log.info("Find All Users");
        return userRepository.findAll();
    }

}
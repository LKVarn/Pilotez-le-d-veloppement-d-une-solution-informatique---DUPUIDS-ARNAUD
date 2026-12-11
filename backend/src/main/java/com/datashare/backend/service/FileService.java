package com.datashare.backend.service;

import com.datashare.backend.entities.File;
import com.datashare.backend.entities.User;
import com.datashare.backend.Repository.FileRepository;
import com.datashare.backend.config.Ressource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final Ressource ressource;

    //#region CRUD
    // Créer un nouveau fichier
    public File createFile(File file) {
        return fileRepository.save(file);
    }

    // Supprimer un fichier à partir de son identifiant
    public void deleteFile(Long id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("File not found with id: " + id));

        fileRepository.delete(file);
    }

    // Récupérer la liste de tous les fichiers
    public List<File> getAllFile() {
        log.info("Find All Files");
        return fileRepository.findAll();
    }

    // Récupérer un fichier à partir de son identifiant
    public File getFileById(Long id) {
        return fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("File not found with id: " + id));
    }

    // Modifier les informations d'un fichier
    public void updateFile(Long id, String name, String description, User owner, String file_token, String password, Integer expiration_delay) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("File not found with id: " + id));

        file.setName(name);
        file.setOwner(owner);
        file.setFileToken(file_token);
        file.setPassword(password);
        file.setExpirationDelay(expiration_delay);

        fileRepository.save(file);
    }
    //#endregion

// Télécharger le contenu physique d'un fichier à partir de son identifiant
public byte[] downloadFile(Long id) throws IOException {

    // Récupérer les informations du fichier
    File file = fileRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "File not found with id: " + id
            ));

    // Récupérer le dossier de stockage
    Path uploadDirectory = ressource.getUploadDirectory();

    // Construire le chemin complet du fichier
    Path filePath = uploadDirectory.resolve(file.getName()).normalize();

    // Vérifier que le fichier se trouve bien dans le dossier autorisé
    if (!filePath.startsWith(uploadDirectory)) {
        throw new SecurityException("Invalid file path");
    }

    // Vérifier que le fichier existe
    if (!Files.exists(filePath)) {
        throw new IllegalArgumentException("Physical file not found");
    }

    // Retourner le contenu du fichier
    return Files.readAllBytes(filePath);
}

    // Récupérer tous les fichiers appartenant à un utilisateur
    public List<File> getFilesByUserId(Long userId) {
        return fileRepository.findByOwnerId(userId);
    }

}
package com.datashare.backend.service;

import com.datashare.backend.entities.File;
import com.datashare.backend.entities.Share;
import com.datashare.backend.entities.User;
import com.datashare.backend.Repository.FileRepository;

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
    public void updateFile(Long id, String name, String description, Share share, User owner, String path) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("File not found with id: " + id));

        file.setName(name);
        file.setDescription(description);
        file.setShare(share);
        file.setOwner(owner);
        file.setPath(path);

        fileRepository.save(file);
    }
    //#endregion

    // Télécharger le contenu physique d'un fichier à partir de son identifiant
    public byte[] downloadFile(Long id) throws IOException {

        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "File not found with id: " + id
                ));

        Path path = Path.of(file.getPath());

        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Physical file not found");
        }

        return Files.readAllBytes(path);
    }

    // Récupérer tous les fichiers appartenant à un utilisateur
    public List<File> getFilesByUserId(Long userId) {
        return fileRepository.findByOwnerId(userId);
    }

}
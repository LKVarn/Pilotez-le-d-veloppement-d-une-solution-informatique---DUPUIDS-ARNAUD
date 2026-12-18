package com.datashare.backend.service;

import com.datashare.backend.entities.File;
import com.datashare.backend.Repository.FileRepository;
import com.datashare.backend.config.Ressource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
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

    // contrainte d'upload
    private static final long MAX_FILE_SIZE = 1024L * 1024 * 1024; // 1 Go
    private static final Set<String> FORBIDDEN_EXTENSIONS = Set.of(
            ".exe",
            ".bat",
            ".ps1");

    // Créer un nouveau fichier
    public File createFile(MultipartFile multipartFile, File file) {
        validateFile(multipartFile);

        // >>> MODIF 1 : on garde l'objet File reçu (propriétaire, token, délai
        // >>> d'expiration) au lieu de le remplacer par un new File()
        file.setName(multipartFile.getOriginalFilename());

        // >>> MODIF 2 : préparation de l'emplacement du fichier sur le disque
        Path uploadDirectory = ressource.getUploadDirectory();
        Path targetPath = uploadDirectory.resolve(file.getName()).normalize();

        if (!targetPath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }
        if (Files.exists(targetPath)) {
            throw new IllegalArgumentException("Un fichier portant ce nom existe déjà");
        }

        File savedFile = fileRepository.save(file);

        // >>> MODIF 2 : écriture du contenu sur le disque
        // (si l'écriture échoue, la transaction est annulée et rien n'est enregistré en base)
        try (InputStream inputStream = multipartFile.getInputStream()) {
            Files.createDirectories(uploadDirectory);
            Files.copy(inputStream, targetPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'enregistrer le fichier", e);
        }

        return savedFile;
    }

    // Supprimer un fichier à partir de son identifiant
    public void deleteFile(Long id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("File not found with id: " + id));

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
                .orElseThrow(() -> new EntityNotFoundException("File not found with id: " + id));
    }

    // Modifier les informations d'un fichier
    public void updateFile(Long id, String name, String password, Integer expiration_delay) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("File not found with id: " + id));

        file.setName(name);
        file.setPassword(password);
        file.setExpirationDelay(expiration_delay);

        fileRepository.save(file);
    }

    // Télécharger le contenu physique d'un fichier à partir de son identifiant
    public byte[] downloadFile(Long id) throws IOException {

        // Récupérer les informations du fichier
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "File not found with id: " + id));

        // Récupérer le dossier de stockage
        Path uploadDirectory = ressource.getUploadDirectory();

        // Construire le chemin complet du fichier
        Path filePath = uploadDirectory.resolve(file.getName()).normalize();

        // Vérifier que le fichier se trouve bien dans le dossier autorisé
        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        // Vérifier que le fichier existe
        if (!Files.exists(filePath)) {
            throw new EntityNotFoundException("Physical file not found");
        }

        // Retourner le contenu du fichier
        return Files.readAllBytes(filePath);
    }

    // Récupérer tous les fichiers appartenant à un utilisateur
    public List<File> getFilesByUserId(Long userId) {
        return fileRepository.findByOwnerId(userId);
    }

    private void validateFile(MultipartFile file) {
        // Vérifier que le fichier n'est pas vide
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide ou invalide");
        }

        // Vérifier la taille (1 Go maximum) -> 413
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new MaxUploadSizeExceededException(MAX_FILE_SIZE);
        }

        // Vérifier le nom
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }
        // Vérifier les extensions interdites
        String lowerCaseFilename = filename.toLowerCase(Locale.ROOT);
        boolean forbidden = FORBIDDEN_EXTENSIONS.stream()
                .anyMatch(lowerCaseFilename::endsWith);
        if (forbidden) {
            throw new IllegalArgumentException(
                    "Ce type de fichier n'est pas autorisé");
        }
    }

}
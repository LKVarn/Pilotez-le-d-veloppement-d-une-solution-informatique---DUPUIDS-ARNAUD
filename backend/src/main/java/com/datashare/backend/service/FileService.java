package com.datashare.backend.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import com.datashare.backend.Repository.FileRepository;
import com.datashare.backend.config.Ressource;
import com.datashare.backend.dto.FileDTO;
import com.datashare.backend.entities.File;
import com.datashare.backend.exception.FileExpiredException;
import com.datashare.backend.mapper.FileDtoMapperImpl;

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
    
    private final PasswordEncoder passwordEncoder;

    // contrainte d'upload
    private static final long MAX_FILE_SIZE = 1024L * 1024 * 1024; // 1 Go
    private static final Set<String> FORBIDDEN_EXTENSIONS = Set.of(
            ".exe",
            ".bat",
            ".ps1");

    // Créer un nouveau fichier
    public File createFile(MultipartFile multipartFile, File file) {
        validateFile(multipartFile);

        file.setName(multipartFile.getOriginalFilename());
        file.setPassword(encodePassword(file.getPassword()));

        Path uploadDirectory = ressource.getUploadDirectory();
        Path targetPath = uploadDirectory.resolve(file.getName()).normalize();

        if (!targetPath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }
        if (Files.exists(targetPath)) {
            throw new IllegalArgumentException("Un fichier portant ce nom existe déjà");
        }

        File savedFile = fileRepository.save(file);
        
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

        Path uploadDirectory = ressource.getUploadDirectory();
        Path filePath = uploadDirectory.resolve(file.getName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        fileRepository.delete(file);

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de supprimer le fichier", e);
        }
    }

    // Récupérer la liste de tous les fichiers
    public List<FileDTO> getAllFile() {
        log.info("Find All Files");

        return fileRepository.findAll()
                .stream()
                .map(this::calculateExpiDate)
                .toList();
    }

    // Récupérer un fichier à partir de son identifiant
    public FileDTO getFileById(Long id) {
        return calculateExpiDate(findFileEntity(id));
    }

    private File findFileEntity(Long id) {
        return fileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("File not found with id: " + id));
    }

    // Modifier les informations d'un fichier
    public void updateFile(Long id, String name, String password, Integer expiration_delay) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("File not found with id: " + id));

        file.setName(name);
        file.setPassword(encodePassword(password));
        file.setExpirationDelay(expiration_delay);

        fileRepository.save(file);
    }

    // Télécharger le contenu physique d'un fichier à partir de son identifiant
    public Resource downloadFile(Long id, String password) throws IOException {

        File file = findFileEntity(id);

        // Vérifier le mot de passe
        checkPassword(file, password);

        // Récupérer le dossier uploads
        Path uploadDirectory = ressource.getUploadDirectory()
                .toAbsolutePath().normalize();

        // Construire le chemin du fichier
        Path filePath = uploadDirectory.resolve(file.getName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        if (!Files.exists(filePath)) {
            throw new EntityNotFoundException("Physical file not found");
        }

        // Lire le fichier depuis uploads
        return new FileSystemResource(filePath);
    }

    // Vérifie le mot de passe uniquement si le fichier est protégé
    private void checkPassword(File file, String password) {
        String storedHash = file.getPassword();

        if (storedHash == null || storedHash.isBlank()) {
            return; // pas de mot de passe : accès libre
        }
        if (password == null || password.isBlank()) {
            throw new AccessDeniedException("Ce fichier est protégé par un mot de passe");
        }
        if (!passwordEncoder.matches(password, storedHash)) {
            throw new AccessDeniedException("Mot de passe incorrect");
        }
    }

    // Récupérer tous les fichiers appartenant à un utilisateur
    public List<FileDTO> getFilesByUserId(Long userId) {
        return fileRepository.findByOwnerId(userId)
                .stream()
                .map(this::calculateExpiDate)
                .toList();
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
    
    // Hache le mot de passe s'il est renseigné, sinon le fichier n'est pas protégé (null)
    private String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            return null;
        }
        return passwordEncoder.encode(rawPassword);
    }

    // Calculer la date d'expiration
    public FileDTO calculateExpiDate(File file) {
        boolean expired = false;

        if (file.getCreated_at() != null && file.getExpirationDelay() != null) {
            LocalDateTime expirationDate = file.getCreated_at().plusDays(file.getExpirationDelay());
            expired = !LocalDateTime.now().isBefore(expirationDate);
        }

        if (expired) {
            deleteExpiredFile(file);
            throw new FileExpiredException("Ce fichier a expiré et n'est plus disponible");
        }

        return new FileDTO(
                file.getId(),
                file.getName(),
                file.getOwner(),
                file.getFileToken(),
                file.getPassword(),
                file.getExpirationDelay(),
                file.getCreated_at(),
                expired,
                file.getTags()
        );
    }

    // Supprimer un fichier expiré : sur le disque puis en base
    private void deleteExpiredFile(File file) {
        Path uploadDirectory = ressource.getUploadDirectory()
                .toAbsolutePath().normalize();
        Path filePath = uploadDirectory.resolve(file.getName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalStateException("Invalid file path " + file.getId());
        }

        try {
            Files.deleteIfExists(filePath);
            fileRepository.delete(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de supprimer le fichier expiré", e);
        }
    }
}
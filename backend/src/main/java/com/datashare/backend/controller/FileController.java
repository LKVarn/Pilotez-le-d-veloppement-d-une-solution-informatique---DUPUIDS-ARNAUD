package com.datashare.backend.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.datashare.backend.dto.FileDTO;
import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;
import com.datashare.backend.entities.User;
import com.datashare.backend.mapper.FileDtoSimplifiedMapper;
import com.datashare.backend.service.FileService;
import com.datashare.backend.service.UserService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final FileDtoSimplifiedMapper fileDtoSimplifiedMapper;
    private final UserService userService;

    // Créer un fichier
    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> createFile(
            @Valid @ModelAttribute FileDTOSimplified fileDtoSimplified,
            @RequestPart("file") MultipartFile multipartFile) {

        // 400 : fichier vide ou manquant
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide ou manquant");
        }

        User owner = userService.getCurrentUser();

        // 404 : utilisateur introuvable
        if (owner == null) {
            throw new EntityNotFoundException("Utilisateur connecté introuvable");
        }

        Integer expirationDelay = Objects.requireNonNullElse(
                fileDtoSimplified.expirationDelay(),
                7
        );

        File file = fileDtoSimplifiedMapper.toEntity(fileDtoSimplified);

        file.setOwner(owner);
        file.setFileToken(UUID.randomUUID().toString());
        file.setExpirationDelay(expirationDelay);

        fileService.createFile(multipartFile, file);

        log.info("Fichier créé avec succès");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(file.getFileToken());
    }

    // Liste de tous les fichiers
    @GetMapping("/files/list")
    public ResponseEntity<List<FileDTO>> getAllFiles() {

        List<FileDTO> files = fileService.getAllFile();

        log.debug("{} fichier(s) récupéré(s)", files.size());

        return ResponseEntity.ok(files);
    }

 // Liste des fichiers d'un utilisateur
    @GetMapping("/files/list/{id}")
    public ResponseEntity<List<FileDTO>> getAllFilesByUserID(@PathVariable Long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant utilisateur invalide");
        }

        userService.getUserByID(id);

        List<FileDTO> files = fileService.getFilesByUserId(id);

        return ResponseEntity.ok(files);
    }

    // Informations du fichier
    @GetMapping("/files/{id}")
    public ResponseEntity<FileDTO> getFileInformation(@PathVariable Long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant fichier invalide");
        }

        FileDTO file = fileService.getFileById(id);

        log.debug("Informations du fichier {} récupérées", id);

        return ResponseEntity.ok(file);
    }

    // Modification du fichier
    @PutMapping("/files/{id}")
    public ResponseEntity<Void> updateFileInfo(
            @PathVariable Long id,
            @Valid @RequestBody FileDTOSimplified request) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant fichier invalide");
        }

        fileService.updateFile(
                id,
                request.name(),
                request.password(),
                request.expirationDelay()
        );

        log.info("Fichier {} modifié avec succès", id);

        return ResponseEntity.noContent().build();
    }

    // Suppression du fichier
    @DeleteMapping("/files/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant fichier invalide");
        }

        fileService.deleteFile(id);

        log.info("Fichier {} supprimé avec succès", id);

        return ResponseEntity.noContent().build();
    }

    
 // Téléchargement du fichier
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id,
            @RequestHeader(value = "X-File-Password", required = false) String password)
            throws IOException {

        FileDTO file = fileService.getFileById(id);
        Resource resource = fileService.downloadFile(id, password);
        
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.name(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(resource.contentLength())
                .body(resource);
    }
}
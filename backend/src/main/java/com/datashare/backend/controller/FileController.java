package com.datashare.backend.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import org.springframework.web.multipart.MultipartFile;

import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;
import com.datashare.backend.entities.User;
import com.datashare.backend.mapper.FileDtoSimplifiedMapper;
import com.datashare.backend.service.FileService;
import com.datashare.backend.service.UserService;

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
    private final MultipartFile multipartFile;

    // Créer un fichier
    @PostMapping("/file")
    public ResponseEntity<String> createFile(
            @Valid @RequestBody FileDTOSimplified fileDtoSimplified,
            @AuthenticationPrincipal UserDetails userDetails) {

        // Récupération du propriétaire connecté
        User owner = userService.getCurrentUser();

        // Attribution de la durée d'expiration (7 jours par défaut)
        Integer expirationDelay = fileDtoSimplified.expirationDelay() != null
                ? fileDtoSimplified.expirationDelay()
                : 7;

        // Conversion du DTO en entité
        File file = fileDtoSimplifiedMapper.toEntity(fileDtoSimplified);

        file.setOwner(owner);
        file.setFileToken(UUID.randomUUID().toString());
        file.setExpirationDelay(expirationDelay);

        fileService.createFile(multipartFile, file);
        log.info("Fichier Créé");
        return ResponseEntity.status(HttpStatus.CREATED).body(file.getFileToken());
    }

    // liste de tout les fichiers
    @GetMapping("/file/list")
    public ResponseEntity<List<File>> getAllFiles() {
        log.debug("Liste des fichiers retournés: " + fileService.getAllFile());
        return ResponseEntity.ok(fileService.getAllFile());
    }

    // liste de tout les fichiers d'un utilisateur
    @GetMapping("/file/list/{id}")
    public ResponseEntity<List<File>> getAllFilesByUserID(@PathVariable Long id) {
        log.debug("Liste des fichiers de l'utilisateur: " + userService.getUserByID(id) + ": " + fileService.getFilesByUserId(id));
        return ResponseEntity.ok(fileService.getFilesByUserId(id));

    }

    // information du fichier
    @GetMapping("/file/{id}")
    public ResponseEntity<File> getFileInformation(@PathVariable Long id) {
        log.debug("Informations du fichier consulté: " + fileService.getFileById(id));
        return ResponseEntity.ok(fileService.getFileById(id));

    }

    // modification du fichier
    @PutMapping("file/{id}")
    public ResponseEntity<Void> updateFileInfo(@PathVariable Long id, @Valid @RequestBody FileDTOSimplified request) {
        fileService.updateFile(id, request.name(), request.password(), request.expirationDelay());
        log.info("Le fichier: " + fileService.getFileById(id) + " a été modifié");
        return ResponseEntity.noContent().build();
    }

    // suppression du fichier
    @DeleteMapping("file/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) {
        fileService.deleteFile(id);
        log.info("Le fichier: " + fileService.getFileById(id) + " a été supprimé");
        return ResponseEntity.noContent().build();
    }

    // Téléchargement du fichier
    @GetMapping("/file/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) throws IOException {

        byte[] fileContent = fileService.downloadFile(id);

        log.info("Le fichier: " + fileService.getFileById(id) + " a été téléchargé");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"file_" + id + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileContent);
    }

}

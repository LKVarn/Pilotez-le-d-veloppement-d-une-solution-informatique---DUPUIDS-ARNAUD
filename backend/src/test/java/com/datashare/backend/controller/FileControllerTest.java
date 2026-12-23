package com.datashare.backend.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.datashare.backend.dto.FileDTO;
import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;
import com.datashare.backend.entities.User;
import com.datashare.backend.mapper.FileDtoSimplifiedMapper;
import com.datashare.backend.service.FileService;
import com.datashare.backend.service.UserService;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class FileControllerTest {

    @Mock
    private FileService fileService;

    @Mock
    private FileDtoSimplifiedMapper fileDtoSimplifiedMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private FileController fileController;

    private final MultipartFile upload =
            new MockMultipartFile("file", "doc.txt", "text/plain", "contenu".getBytes());

    // ---------- Création ----------

    @Test
    void createFile_renvoie201AvecLeToken() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);
        User owner = mock(User.class);
        File file = new File();
        when(request.expirationDelay()).thenReturn(3);
        when(userService.getCurrentUser()).thenReturn(owner);
        when(fileDtoSimplifiedMapper.toEntity(request)).thenReturn(file);

        ResponseEntity<String> response = fileController.createFile(request, upload);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(file.getFileToken(), response.getBody());
        assertDoesNotThrow(() -> UUID.fromString(response.getBody()));
        assertSame(owner, file.getOwner());
        assertEquals(3, file.getExpirationDelay());
        verify(fileService).createFile(upload, file);
    }

    @Test
    void createFile_appliqueUnDelaiDe7JoursParDefaut() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);
        User owner = mock(User.class);
        File file = new File();
        when(request.expirationDelay()).thenReturn(null);
        when(userService.getCurrentUser()).thenReturn(owner);
        when(fileDtoSimplifiedMapper.toEntity(request)).thenReturn(file);

        fileController.createFile(request, upload);

        assertEquals(7, file.getExpirationDelay());
    }

    @Test
    void createFile_refuseUnFichierNull() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);

        assertThrows(IllegalArgumentException.class,
                () -> fileController.createFile(request, null));
        verifyNoInteractions(fileService);
    }

    @Test
    void createFile_refuseUnFichierVide() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);
        MultipartFile vide = new MockMultipartFile("file", "doc.txt", "text/plain", new byte[0]);

        assertThrows(IllegalArgumentException.class,
                () -> fileController.createFile(request, vide));
        verifyNoInteractions(fileService);
    }

    @Test
    void createFile_utilisateurIntrouvable() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);
        when(userService.getCurrentUser()).thenReturn(null);

        assertThrows(EntityNotFoundException.class,
                () -> fileController.createFile(request, upload));
        verifyNoInteractions(fileService);
    }

    // ---------- Consultation ----------

    @Test
    void getAllFiles_renvoieLaListe() {
        List<FileDTO> files = List.of(mock(FileDTO.class));
        when(fileService.getAllFile()).thenReturn(files);

        ResponseEntity<List<FileDTO>> response = fileController.getAllFiles();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(files, response.getBody());
    }

    @Test
    void getAllFilesByUserID_renvoieLaListe() {
        List<FileDTO> files = List.of(mock(FileDTO.class));
        when(fileService.getFilesByUserId(5L)).thenReturn(files);

        ResponseEntity<List<FileDTO>> response = fileController.getAllFilesByUserID(5L);

        assertSame(files, response.getBody());
        verify(userService).getUserByID(5L);
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void getAllFilesByUserID_identifiantInvalide(long id) {
        assertThrows(IllegalArgumentException.class,
                () -> fileController.getAllFilesByUserID(id));
        verifyNoInteractions(userService, fileService);
    }

    @Test
    void getFileInformation_renvoieLeFichier() {
        FileDTO file = mock(FileDTO.class);
        when(fileService.getFileById(1L)).thenReturn(file);

        ResponseEntity<FileDTO> response = fileController.getFileInformation(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(file, response.getBody());
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void getFileInformation_identifiantInvalide(long id) {
        assertThrows(IllegalArgumentException.class,
                () -> fileController.getFileInformation(id));
        verifyNoInteractions(fileService);
    }

    // ---------- Modification ----------

    @Test
    void updateFileInfo_renvoie204() {
        FileDTOSimplified request = mock(FileDTOSimplified.class);
        when(request.name()).thenReturn("nouveau.txt");
        when(request.password()).thenReturn("secret");
        when(request.expirationDelay()).thenReturn(3);

        ResponseEntity<Void> response = fileController.updateFileInfo(1L, request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(fileService).updateFile(1L, "nouveau.txt", "secret", 3);
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void updateFileInfo_identifiantInvalide(long id) {
        FileDTOSimplified request = mock(FileDTOSimplified.class);

        assertThrows(IllegalArgumentException.class,
                () -> fileController.updateFileInfo(id, request));
        verifyNoInteractions(fileService);
    }

    // ---------- Suppression ----------

    @Test
    void deleteFile_renvoie204() {
        ResponseEntity<Void> response = fileController.deleteFile(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(fileService).deleteFile(1L);
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void deleteFile_identifiantInvalide(long id) {
        assertThrows(IllegalArgumentException.class,
                () -> fileController.deleteFile(id));
        verifyNoInteractions(fileService);
    }

    // ---------- Téléchargement ----------

    @Test
    void downloadFile_renvoieLeContenuEnPieceJointe() throws IOException {
        FileDTO file = mock(FileDTO.class);
        Resource resource = new ByteArrayResource("contenu".getBytes());
        when(file.name()).thenReturn("doc.txt");
        when(fileService.getFileById(1L)).thenReturn(file);
        when(fileService.downloadFile(1L, "secret")).thenReturn(resource);

        ResponseEntity<Resource> response = fileController.downloadFile(1L, "secret");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(resource, response.getBody());
        assertEquals(MediaType.APPLICATION_OCTET_STREAM, response.getHeaders().getContentType());
        assertEquals(7, response.getHeaders().getContentLength());
        String disposition = response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertTrue(disposition.startsWith("attachment"));
        assertTrue(disposition.contains("doc.txt"));
    }
}
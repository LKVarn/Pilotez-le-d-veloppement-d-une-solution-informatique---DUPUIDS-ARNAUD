package com.datashare.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import com.datashare.backend.Repository.FileRepository;
import com.datashare.backend.config.Ressource;
import com.datashare.backend.entities.File;
import com.datashare.backend.exception.FileExpiredException;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @Mock
    private Ressource ressource;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private FileService fileService;

    @TempDir
    Path uploadDir;

    // ---------- Création ----------

    @Test
    void createFile_enregistreLeFichierEtHacheLeMotDePasse() throws IOException {
        File file = new File();
        file.setPassword("secret");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);
        when(passwordEncoder.encode("secret")).thenReturn("hash");
        when(fileRepository.save(file)).thenReturn(file);

        File saved = fileService.createFile(upload("doc.txt"), file);

        assertSame(file, saved);
        assertEquals("doc.txt", saved.getName());
        assertEquals("hash", saved.getPassword());
        assertEquals("contenu", Files.readString(uploadDir.resolve("doc.txt")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "   ")
    void createFile_sansMotDePasse(String password) {
        File file = new File();
        file.setPassword(password);
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);
        when(fileRepository.save(file)).thenReturn(file);

        fileService.createFile(upload("doc.txt"), file);

        assertNull(file.getPassword());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void createFile_refuseUnFichierNull() {
        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(null, new File()));
    }

    @Test
    void createFile_refuseUnFichierVide() {
        MultipartFile vide = new MockMultipartFile("file", "doc.txt", "text/plain", new byte[0]);

        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(vide, new File()));
    }

    @Test
    void createFile_refuseUnFichierTropGros() {
        MultipartFile gros = mock(MultipartFile.class);
        when(gros.getSize()).thenReturn(1024L * 1024 * 1024 + 1);

        assertThrows(MaxUploadSizeExceededException.class,
                () -> fileService.createFile(gros, new File()));
    }

    @Test
    void createFile_refuseUnNomNull() {
        MultipartFile sansNom = mock(MultipartFile.class);
        when(sansNom.getSize()).thenReturn(10L);

        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(sansNom, new File()));
    }

    @ParameterizedTest
    @ValueSource(strings = { "virus.exe", "script.BAT", "script.ps1" })
    void createFile_refuseLesExtensionsInterdites(String nom) {
        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(upload(nom), new File()));
        verifyNoInteractions(fileRepository);
    }

    @Test
    void createFile_refuseUnCheminHorsDuDossier() {
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(upload("../doc.txt"), new File()));
        verifyNoInteractions(fileRepository);
    }

    @Test
    void createFile_refuseUnNomDejaPris() throws IOException {
        Files.writeString(uploadDir.resolve("doc.txt"), "ancien");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(IllegalArgumentException.class,
                () -> fileService.createFile(upload("doc.txt"), new File()));
        verifyNoInteractions(fileRepository);
    }

    @Test
    void createFile_transformeUneErreurDeLecture() throws IOException {
        MultipartFile casse = mock(MultipartFile.class);
        when(casse.getSize()).thenReturn(10L);
        when(casse.getOriginalFilename()).thenReturn("doc.txt");
        when(casse.getInputStream()).thenThrow(new IOException("panne"));
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(UncheckedIOException.class,
                () -> fileService.createFile(casse, new File()));
    }

    // ---------- Suppression ----------

    @Test
    void deleteFile_supprimeEnBaseEtSurLeDisque() throws IOException {
        Path physique = Files.writeString(uploadDir.resolve("doc.txt"), "contenu");
        File file = existingFile("doc.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        fileService.deleteFile(1L);

        verify(fileRepository).delete(file);
        assertFalse(Files.exists(physique));
    }

    @Test
    void deleteFile_fichierInexistant() {
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> fileService.deleteFile(1L));
    }

    @Test
    void deleteFile_refuseUnCheminHorsDuDossier() {
        existingFile("../doc.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(IllegalArgumentException.class, () -> fileService.deleteFile(1L));
        verify(fileRepository, never()).delete(any(File.class));
    }

    @Test
    void deleteFile_transformeUneErreurDisque() throws IOException {
        nonEmptyDirectory("bloque");
        existingFile("bloque");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(UncheckedIOException.class, () -> fileService.deleteFile(1L));
    }

    // ---------- Consultation et expiration ----------

    @Test
    void getAllFile_renvoieTousLesFichiers() {
        when(fileRepository.findAll()).thenReturn(List.of(new File(), new File()));

        assertEquals(2, fileService.getAllFile().size());
    }

    @Test
    void getFilesByUserId_renvoieLesFichiersDuProprietaire() {
        when(fileRepository.findByOwnerId(5L)).thenReturn(List.of(new File()));

        assertEquals(1, fileService.getFilesByUserId(5L).size());
    }

    @Test
    void getFileById_fichierValide() {
        File file = existingFile("doc.txt");
        file.setExpirationDelay(7);
        ReflectionTestUtils.setField(file, "created_at", LocalDateTime.now());

        assertNotNull(fileService.getFileById(1L));
        verify(fileRepository, never()).delete(any(File.class));
    }

    @Test
    void getFileById_sansDelaiDExpiration() {
        File file = existingFile("doc.txt");
        ReflectionTestUtils.setField(file, "created_at", LocalDateTime.now().minusYears(1));
        file.setExpirationDelay(null);

        assertNotNull(fileService.getFileById(1L));
    }

    @Test
    void getFileById_sansDateDeCreation() {
        File file = existingFile("doc.txt");
        ReflectionTestUtils.setField(file, "created_at", null);
        file.setExpirationDelay(1);

        assertNotNull(fileService.getFileById(1L));
    }

    @Test
    void getFileById_fichierInexistant() {
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> fileService.getFileById(1L));
    }

    @Test
    void getFileById_fichierExpire_leSupprime() throws IOException {
        Path physique = Files.writeString(uploadDir.resolve("doc.txt"), "contenu");
        File file = expiredFile("doc.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(FileExpiredException.class, () -> fileService.getFileById(1L));

        verify(fileRepository).delete(file);
        assertFalse(Files.exists(physique));
    }

    @Test
    void getFileById_fichierExpireAvecCheminInvalide() {
        expiredFile("../doc.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(IllegalStateException.class, () -> fileService.getFileById(1L));
        verify(fileRepository, never()).delete(any(File.class));
    }

    @Test
    void getFileById_fichierExpireAvecErreurDisque() throws IOException {
        nonEmptyDirectory("bloque");
        expiredFile("bloque");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(UncheckedIOException.class, () -> fileService.getFileById(1L));
        verify(fileRepository, never()).delete(any(File.class));
    }

    // ---------- Modification ----------

    @Test
    void updateFile_metAJourLesInformations() {
        File file = existingFile("ancien.txt");
        when(passwordEncoder.encode("secret")).thenReturn("hash");

        fileService.updateFile(1L, "nouveau.txt", "secret", 3);

        assertEquals("nouveau.txt", file.getName());
        assertEquals("hash", file.getPassword());
        assertEquals(3, file.getExpirationDelay());
        verify(fileRepository).save(file);
    }

    @Test
    void updateFile_fichierInexistant() {
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> fileService.updateFile(1L, "a.txt", null, 1));
    }

    // ---------- Téléchargement ----------

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "   ")
    void downloadFile_nonProtege(String hash) throws IOException {
        Files.writeString(uploadDir.resolve("doc.txt"), "contenu");
        existingFile("doc.txt").setPassword(hash);
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        Resource resource = fileService.downloadFile(1L, null);

        assertEquals("doc.txt", resource.getFilename());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void downloadFile_bonMotDePasse() throws IOException {
        Files.writeString(uploadDir.resolve("doc.txt"), "contenu");
        existingFile("doc.txt").setPassword("hash");
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertTrue(fileService.downloadFile(1L, "secret").exists());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "   ")
    void downloadFile_motDePasseAbsent(String password) {
        existingFile("doc.txt").setPassword("hash");

        assertThrows(AccessDeniedException.class,
                () -> fileService.downloadFile(1L, password));
    }

    @Test
    void downloadFile_mauvaisMotDePasse() {
        existingFile("doc.txt").setPassword("hash");
        when(passwordEncoder.matches("faux", "hash")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> fileService.downloadFile(1L, "faux"));
    }

    @Test
    void downloadFile_refuseUnCheminHorsDuDossier() {
        existingFile("../doc.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(IllegalArgumentException.class,
                () -> fileService.downloadFile(1L, null));
    }

    @Test
    void downloadFile_fichierPhysiqueIntrouvable() {
        existingFile("absent.txt");
        when(ressource.getUploadDirectory()).thenReturn(uploadDir);

        assertThrows(EntityNotFoundException.class,
                () -> fileService.downloadFile(1L, null));
    }

    // ---------- Outils ----------

    private MockMultipartFile upload(String nom) {
        return new MockMultipartFile("file", nom, "text/plain", "contenu".getBytes());
    }

    // Fichier présent en base (identifiant 1)
    private File existingFile(String nom) {
        File file = new File();
        file.setName(nom);
        when(fileRepository.findById(1L)).thenReturn(Optional.of(file));
        return file;
    }

    private File expiredFile(String nom) {
        File file = existingFile(nom);
        file.setExpirationDelay(1);
        ReflectionTestUtils.setField(file, "created_at", LocalDateTime.now().minusDays(10));
        return file;
    }

    // Un dossier non vide ne peut pas être supprimé : provoque une IOException
    private void nonEmptyDirectory(String nom) throws IOException {
        Path dossier = Files.createDirectory(uploadDir.resolve(nom));
        Files.writeString(dossier.resolve("contenu.txt"), "x");
    }
}
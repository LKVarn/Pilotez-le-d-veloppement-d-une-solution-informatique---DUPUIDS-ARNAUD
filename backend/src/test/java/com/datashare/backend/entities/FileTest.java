
package com.datashare.backend.entities;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FileTest {

    private File file;
    private User owner;

    @BeforeEach
    void setUp() {
        owner = new User();

        file = new File(
            1L,
            "document.pdf",
            owner,
            "token123",
            "hashedPassword",
            Set.of("travail", "important"),
            7,
            LocalDateTime.of(2026, 12, 18, 10, 0),
            LocalDateTime.of(2026, 12, 18, 11, 0)
        );
    }

    @Test
    void shouldCreateFileWithAllArgsConstructor() {
        assertNotNull(file);
        assertEquals(1L, file.getId());
        assertEquals("document.pdf", file.getName());
        assertSame(owner, file.getOwner());
        assertEquals("token123", file.getFileToken());
        assertEquals("hashedPassword", file.getPassword());
        assertEquals(Set.of("travail", "important"), file.getTags());
        assertEquals(7, file.getExpirationDelay());
    }

    @Test
    void shouldCreateFileWithNoArgsConstructor() {
        File newFile = new File();

        assertNotNull(newFile);
        assertNull(newFile.getId());
        assertNull(newFile.getName());
        assertNull(newFile.getOwner());
        assertNull(newFile.getFileToken());
        assertNull(newFile.getPassword());

        // Les tags sont initialisés avec un HashSet vide
        assertNotNull(newFile.getTags());
        assertTrue(newFile.getTags().isEmpty());

        // Le délai d'expiration vaut 7 par défaut
        assertEquals(7, newFile.getExpirationDelay());

        assertNull(newFile.getCreated_at());
        assertNull(newFile.getUpdated_at());
    }

    @Test
    void shouldUpdateFileProperties() {
        User newOwner = new User();
        Set<String> newTags = Set.of("projet", "personnel");

        file.setId(2L);
        file.setName("image.png");
        file.setOwner(newOwner);
        file.setFileToken("newToken");
        file.setPassword("newHashedPassword");
        file.setTags(newTags);
        file.setExpirationDelay(3);

        assertEquals(2L, file.getId());
        assertEquals("image.png", file.getName());
        assertSame(newOwner, file.getOwner());
        assertEquals("newToken", file.getFileToken());
        assertEquals("newHashedPassword", file.getPassword());
        assertEquals(newTags, file.getTags());
        assertEquals(3, file.getExpirationDelay());
    }

    @Test
    void shouldAcceptEmptyTags() {
        file.setTags(Set.of());

        assertNotNull(file.getTags());
        assertTrue(file.getTags().isEmpty());
    }

    @Test
    void shouldUpdateCreationAndModificationDates() {
        LocalDateTime createdAt =
            LocalDateTime.of(2026, 12, 18, 10, 0);

        LocalDateTime updatedAt =
            LocalDateTime.of(2026, 12, 18, 12, 0);

        file.setCreated_at(createdAt);
        file.setUpdated_at(updatedAt);

        assertEquals(createdAt, file.getCreated_at());
        assertEquals(updatedAt, file.getUpdated_at());
    }

    @Test
    void shouldImplementEqualsAndHashCode() {
        File anotherFile = new File(
            1L,
            "document.pdf",
            owner,
            "token123",
            "hashedPassword",
            Set.of("travail", "important"),
            7,
            file.getCreated_at(),
            file.getUpdated_at()
        );

        assertEquals(file, anotherFile);
        assertEquals(file.hashCode(), anotherFile.hashCode());
    }

    @Test
    void shouldImplementToString() {
        assertNotNull(file.toString());
        assertTrue(file.toString().contains("document.pdf"));
    }
}

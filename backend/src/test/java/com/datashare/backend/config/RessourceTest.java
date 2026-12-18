
package com.datashare.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RessourceTest {

    private Ressource ressource;

    @BeforeEach
    void setUp() {
        ressource = new Ressource();
    }

    @Test
    void shouldCreateRessource() {
        assertNotNull(ressource);
    }

    @Test
    void shouldReturnUploadDirectory() {
        Path uploadDirectory = ressource.getUploadDirectory();

        assertNotNull(uploadDirectory);
        assertTrue(uploadDirectory.isAbsolute());
    }

    @Test
    void shouldReturnNormalizedUploadDirectory() {
        Path uploadDirectory = ressource.getUploadDirectory();

        assertEquals(
            uploadDirectory.normalize(),
            uploadDirectory
        );
    }

    @Test
    void shouldReturnUploadsDirectory() {
        Path expectedDirectory = Paths.get("uploads")
            .toAbsolutePath()
            .normalize();

        assertEquals(expectedDirectory, ressource.getUploadDirectory());
    }
}

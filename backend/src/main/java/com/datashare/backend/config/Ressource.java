
package com.datashare.backend.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;

@Configuration
public class Ressource {

    // Dossier dans lequel seront stockés les fichiers
    private final Path uploadDirectory = Paths.get("uploads");

    // Récupérer le chemin du dossier de stockage
    public Path getUploadDirectory() {
        return uploadDirectory.toAbsolutePath().normalize();
    }
}

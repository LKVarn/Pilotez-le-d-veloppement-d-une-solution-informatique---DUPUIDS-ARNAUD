
package com.datashare.backend.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;

class FileDtoSimplifiedMapperTest {

    private FileDtoSimplifiedMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(FileDtoSimplifiedMapper.class);
    }

    @Test
    void shouldMapFileDTOSimplifiedToEntity() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7
        );

        File file = mapper.toEntity(dto);

        assertNotNull(file);
        assertEquals("document.pdf", file.getName());
        assertEquals("password123", file.getPassword());
        assertEquals(7, file.getExpirationDelay());
    }

    @Test
    void shouldIgnoreTechnicalFields() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7
        );

        File file = mapper.toEntity(dto);

        assertNull(file.getId());
        assertNull(file.getCreated_at());
        assertNull(file.getUpdated_at());
        assertNull(file.getFileToken());
        assertNull(file.getOwner());
    }

    @Test
    void shouldMapNullPassword() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            null,
            7
        );

        File file = mapper.toEntity(dto);

        assertNotNull(file);
        assertNull(file.getPassword());
    }

    @Test
    void shouldReturnNullWhenDTOIsNull() {
        File file = mapper.toEntity(null);

        assertNull(file);
    }
}
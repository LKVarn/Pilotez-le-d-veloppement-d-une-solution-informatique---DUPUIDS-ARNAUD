package com.datashare.backend.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mapstruct.factory.Mappers;

import com.datashare.backend.dto.FileDTO;
import com.datashare.backend.entities.File;
import com.datashare.backend.entities.User;

class FileDtoMapperTest {

    private FileDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(FileDtoMapper.class);
    }

    @Test
    void shouldMapFileDTOToEntity() {
        User owner = new User();
        Set<String> tags = Set.of("travail", "important");

        FileDTO dto = new FileDTO(
            1L,
            "document.pdf",
            owner,
            "token123",
            "password123",
            7,
            null,
            false,
            tags
        );

        File file = mapper.toEntity(dto);

        assertNotNull(file);
        assertEquals("document.pdf", file.getName());
        assertSame(owner, file.getOwner());
        assertEquals("token123", file.getFileToken());
        assertEquals("password123", file.getPassword());
        assertEquals(7, file.getExpirationDelay());
        assertEquals(tags, file.getTags());
    }

    @Test
    void shouldIgnoreIdAndTimestamps() {
        FileDTO dto = new FileDTO(
            1L,
            "document.pdf",
            new User(),
            "token123",
            "password123",
            7,
            null,
            false,
            Set.of()
        );

        File file = mapper.toEntity(dto);

        assertNull(file.getId());
        assertNull(file.getCreated_at());
        assertNull(file.getUpdated_at());
    }

    @Test
    void shouldMapNullPassword() {
        FileDTO dto = new FileDTO(
            1L,
            "document.pdf",
            new User(),
            "token123",
            null,
            7,
            null,
            false,
            Set.of()
        );

        File file = mapper.toEntity(dto);

        assertNotNull(file);
        assertNull(file.getPassword());
    }

    @Test
    void shouldMapEmptyTags() {
        FileDTO dto = new FileDTO(
            1L,
            "document.pdf",
            new User(),
            "token123",
            "password123",
            7,
            null,
            false,
            Set.of()
        );

        File file = mapper.toEntity(dto);

        assertNotNull(file);
        assertNotNull(file.getTags());
        assertTrue(file.getTags().isEmpty());
    }

    @Test
    void shouldReturnNullWhenDTOIsNull() {
        File file = mapper.toEntity(null);

        assertNull(file);
    }
}
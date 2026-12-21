
package com.datashare.backend.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;

import org.mapstruct.factory.Mappers;

class UserDtoMapperTest {

    private UserDtoMapper userDtoMapper;

    @BeforeEach
    void setUp() {
        userDtoMapper = Mappers.getMapper(UserDtoMapper.class);
    }

    @Test
    void testToEntity() {
        // Arrange
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            "password123"
        );

        // Act
        User user = userDtoMapper.toEntity(dto);

        // Assert
        assertNotNull(user);

        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("johndoe@mail.com", user.getEmail());
        assertEquals("password123", user.getPassword());
    }

    @Test
    void testIgnoredFieldsAreNull() {
        // Arrange
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe",
            "password123"
        );

        // Act
        User user = userDtoMapper.toEntity(dto);

        // Assert
        assertNull(user.getId());
        assertNull(user.getCreated_at());
        assertNull(user.getUpdated_at());
    }

    @Test
    void testToEntityWithNullFields() {
        // Arrange
        RegisterDTO dto = new RegisterDTO(
            null,
            null,
            null,
            null
        );

        // Act
        User user = userDtoMapper.toEntity(dto);

        // Assert
        assertNotNull(user);

        assertNull(user.getFirstName());
        assertNull(user.getLastName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
    }

    @Test
    void testToEntityWithNullDTO() {
        User user = userDtoMapper.toEntity(null);

        assertNull(user);
    }
}

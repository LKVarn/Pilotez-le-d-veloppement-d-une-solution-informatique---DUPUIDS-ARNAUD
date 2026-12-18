
package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class FileDTOTest {

    private Validator validator;
    private ValidatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldCreateValidFileDTO() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            "password123",
            30
        );

        Set<ConstraintViolation<FileDTO>> violations =
            validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanSixCharacters() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            "abc",
            30
        );

        Set<ConstraintViolation<FileDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "Le mot de passe doit contenir au minimum 6 caractères",
            violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldAcceptPasswordWithExactlySixCharacters() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            "abcdef",
            30
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectZeroExpirationDelay() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            "password123",
            0
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNegativeExpirationDelay() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            "password123",
            -5
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNullPasswordAndExpirationDelay() {
        FileDTO dto = new FileDTO(
            "document.pdf",
            null,
            "token123",
            null,
            null
        );

        assertTrue(validator.validate(dto).isEmpty());
    }
}

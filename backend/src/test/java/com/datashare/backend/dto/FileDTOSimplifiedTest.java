
package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class FileDTOSimplifiedTest {

    private Validator validator;
    private ValidatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldCreateValidFileDTOSimplified() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankName() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "",
            "password123",
            7
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals("name", violations.iterator().next()
            .getPropertyPath().toString());
    }

    @Test
    void shouldRejectNullName() {
        FileDTOSimplified dto = new FileDTOSimplified(
            null,
            "password123",
            7
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanSixCharacters() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "abc",
            7
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "Le mot de passe doit contenir au minimum 6 caractères",
            violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldAcceptPasswordWithExactlySixCharacters() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "abcdef",
            7
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNullPassword() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            null,
            7
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNullExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            null
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectZeroExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            0
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNegativeExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            -1
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectExpirationDelayGreaterThanSevenDays() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            8
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "Le délai d'expiration ne peut pas dépasser 7 jours",
            violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldAcceptExpirationDelayOfOneDay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            1
        );

        assertTrue(validator.validate(dto).isEmpty());
    }
}
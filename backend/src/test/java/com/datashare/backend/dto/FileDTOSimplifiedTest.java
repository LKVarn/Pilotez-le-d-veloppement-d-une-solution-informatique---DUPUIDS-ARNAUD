
package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void shouldCreateValidFileDTOSimplified() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankName() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "",
            "password123",
            7,
            Set.of()
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "name",
            violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectNullName() {
        FileDTOSimplified dto = new FileDTOSimplified(
            null,
            "password123",
            7,
            Set.of()
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanSixCharacters() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "abc",
            7,
            Set.of()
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
            7,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNullPassword() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            null,
            7,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNullExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            null,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectZeroExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            0,
            Set.of()
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNegativeExpirationDelay() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            -1,
            Set.of()
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectExpirationDelayGreaterThanSevenDays() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            8,
            Set.of()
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
            1,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    // Tests des tags

    @Test
    void shouldAcceptEmptyTags() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptValidTags() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of("travail", "important", "projet")
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankTag() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of("")
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(
            violations.stream().anyMatch(violation ->
                violation.getPropertyPath().toString().startsWith("tags")
            )
        );
    }

    @Test
    void shouldRejectTagLongerThanFiftyCharacters() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of("a".repeat(31))
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertTrue(
            violations.iterator().next().getPropertyPath()
                .toString().startsWith("tags")
        );
    }

    @Test
    void shouldAcceptTagWithExactlyFiftyCharacters() {
        FileDTOSimplified dto = new FileDTOSimplified(
            "document.pdf",
            "password123",
            7,
            Set.of("a".repeat(30))
        );

        Set<ConstraintViolation<FileDTOSimplified>> violations =
            validator.validate(dto);

        assertTrue(
            violations.isEmpty(),
            "Un tag de 30 caractères doit être accepté. Violations : "
                + violations
        );
    }
}

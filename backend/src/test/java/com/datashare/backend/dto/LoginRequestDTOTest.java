package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class LoginRequestDTOTest {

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
    void testValidLoginRequest() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "johndoe@mail.com",
            "password123"
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void testInvalidEmail() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "",
            "password123"
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "email",
            violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void testInvalidPassword() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "johndoe@mail.com",
            ""
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(2, violations.size());

        assertTrue(violations.stream().allMatch(
            violation ->
                violation.getPropertyPath().toString().equals("password")
        ));
    }

    @Test
    void testNullEmail() {
        LoginRequestDTO dto = new LoginRequestDTO(
            null,
            "password123"
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "email",
            violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void testNullPassword() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "johndoe@mail.com",
            null
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "password",
            violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void testBlankEmailAndPassword() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "   ",
            "   "
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(4, violations.size());

        Map<String, Long> violationsByField = violations.stream()
            .collect(Collectors.groupingBy(
                violation -> violation.getPropertyPath().toString(),
                Collectors.counting()
            ));

        assertEquals(2L, violationsByField.get("email"));
        assertEquals(2L, violationsByField.get("password"));
    }

    @Test
    void testRecordAccessors() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "johndoe@mail.com",
            "password123"
        );

        assertEquals("johndoe@mail.com", dto.email());
        assertEquals("password123", dto.password());
    }
}
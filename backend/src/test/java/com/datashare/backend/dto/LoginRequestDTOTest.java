
package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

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
    void testInvalidUsername() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "",
            "password123"
        );

        Set<ConstraintViolation<LoginRequestDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals(
            "mail@mail.com",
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

        assertEquals(1, violations.size());
        assertEquals(
            "password",
            violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void testNullUsername() {
        LoginRequestDTO dto = new LoginRequestDTO(
            null,
            "password123"
        );

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void testNullPassword() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "johndoe@mail.com",
            null
        );

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void testBlankUsernameAndPassword() {
        LoginRequestDTO dto = new LoginRequestDTO(
            "   ",
            "   "
        );

        assertEquals(2, validator.validate(dto).size());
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

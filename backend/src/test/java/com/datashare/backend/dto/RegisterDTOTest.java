
package com.datashare.backend.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class RegisterDTOTest {

    private Validator validator;
    private ValidatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidRegisterDTO() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            "password123"
        );

        Set<ConstraintViolation<RegisterDTO>> violations =
            validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void testFirstNameNotBlank() {
        RegisterDTO dto = new RegisterDTO(
            "",
            "Doe",
            "johndoe@mail.com",
            "password123"
        );

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void testLastNameNotBlank() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            " ",
            "johndoe@mail.com",
            "password123"
        );

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void testUsernameNotBlank() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "",
            "password123"
        );

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void testPasswordNotBlank() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            ""
        );

        Set<ConstraintViolation<RegisterDTO>> violations =
            validator.validate(dto);

        assertTrue(violations.stream().anyMatch(v ->
            v.getPropertyPath().toString().equals("password")
            && v.getConstraintDescriptor()
                 .getAnnotation()
                 .annotationType()
                 .equals(jakarta.validation.constraints.NotBlank.class)
        ));
    }

    @Test
    void testPasswordMinimumSize() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            "pass123"
        );

        Set<ConstraintViolation<RegisterDTO>> violations =
            validator.validate(dto);

        assertEquals(1, violations.size());

        ConstraintViolation<RegisterDTO> violation =
            violations.iterator().next();

        assertEquals("password", violation.getPropertyPath().toString());

        assertEquals(
            "Le mot de passe doit contenir au minimum 8 caractères",
            violation.getMessage()
        );
    }

    @Test
    void testPasswordExactlyEightCharacters() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            "pass1234"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void testNullFields() {
        RegisterDTO dto = new RegisterDTO(
            null,
            null,
            null,
            null
        );

        Set<ConstraintViolation<RegisterDTO>> violations =
            validator.validate(dto);

        assertEquals(4, violations.size());
    }

    @Test
    void testRecordAccessors() {
        RegisterDTO dto = new RegisterDTO(
            "John",
            "Doe",
            "johndoe@mail.com",
            "password123"
        );

        assertEquals("John", dto.firstName());
        assertEquals("Doe", dto.lastName());
        assertEquals("johndoe@mail.com", dto.email());
        assertEquals("password123", dto.password());
    }
}

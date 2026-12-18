
package com.datashare.backend.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Set;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/files");
    }

    @Test
    void shouldHandleIllegalArgumentException() {
        var response = handler.handleIllegalArgument(
            new IllegalArgumentException("Données invalides"),
            request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Données invalides", response.getBody().message());
        assertEquals("/files", response.getBody().path());
    }

    @Test
    void shouldHandleBadCredentialsException() {
        var response = handler.handleBadCredentials(
            new BadCredentialsException("Bad credentials"),
            request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Identifiants incorrects", response.getBody().message());
    }

    @Test
    void shouldHandleEntityNotFoundException() {
        var response = handler.handleNotFound(
            new EntityNotFoundException("Fichier introuvable"),
            request
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Fichier introuvable", response.getBody().message());
    }

    @Test
    void shouldHandleAccessDeniedException() {
        var response = handler.handleAccessDenied(
            new AccessDeniedException("Accès interdit"),
            request
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Accès interdit", response.getBody().message());
    }

    @Test
    void shouldHandleNoResourceFoundException() {
        var exception = mock(
            org.springframework.web.servlet.resource.NoResourceFoundException.class
        );

        var response = handler.handleNoResource(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Ressource introuvable", response.getBody().message());
    }

    @Test
    void shouldHandleMethodNotSupportedException() {
        var exception = new HttpRequestMethodNotSupportedException("PATCH");

        var response = handler.handleMethodNotSupported(exception, request);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertTrue(response.getBody().message().contains("PATCH"));
    }

    @Test
    void shouldHandleDataIntegrityViolationException() {
        var exception = new DataIntegrityViolationException(
            "Duplicate entry"
        );

        var response = handler.handleConflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
            "Cette opération entre en conflit avec les données existantes",
            response.getBody().message()
        );
    }

    @Test
    void shouldHandleGeneralException() {
        var response = handler.handleGeneral(
            new RuntimeException("Erreur interne"),
            request
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(
            "Une erreur interne est survenue",
            response.getBody().message()
        );
    }

    @Test
    void shouldReturnTimestampAndPath() {
        var response = handler.handleIllegalArgument(
            new IllegalArgumentException("Erreur"),
            request
        );

        assertNotNull(response.getBody().timestamp());
        assertEquals("/files", response.getBody().path());
        assertEquals(400, response.getBody().status());
    }
}
package com.datashare.backend.exception;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.datashare.backend.exception.GlobalExceptionHandler.ErrorResponse;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/files/1");

    @Test
    void argumentInvalide_400() {
        check(handler.handleIllegalArgument(new IllegalArgumentException("invalide"), request),
                HttpStatus.BAD_REQUEST, "invalide");
    }

    @Test
    void mauvaisIdentifiants_401() {
        check(handler.handleBadCredentials(new BadCredentialsException("x"), request),
                HttpStatus.UNAUTHORIZED, "Identifiants incorrects");
    }

    @Test
    void violationDeContrainte_400() {
        Set<ConstraintViolation<?>> violations = new LinkedHashSet<>();
        violations.add(violation("getFile.id", "doit être positif"));

        ResponseEntity<ErrorResponse> response = handler.handleConstraintViolation(
                new ConstraintViolationException(violations), request);

        check(response, HttpStatus.BAD_REQUEST, "id : doit être positif");
        assertEquals(Map.of("id", "doit être positif"), response.getBody().fieldErrors());
    }

    @Test
    void violationDeContrainte_sansDetail() {
        check(handler.handleConstraintViolation(
                        new ConstraintViolationException(Set.of()), request),
                HttpStatus.BAD_REQUEST, "Données invalides");
    }

    @Test
    void dtoInvalide_400() {
        BindingResult result = new BeanPropertyBindingResult(new Object(), "dto");
        result.addError(new FieldError("dto", "email", "Email invalide"));
        result.addError(new FieldError("dto", "email", "Second message"));
        result.addError(new FieldError("dto", "name", null, false, null, null, null));

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(validationException(result), request);

        check(response, HttpStatus.BAD_REQUEST, "email : Email invalide");
        assertEquals(Map.of("email", "Email invalide", "name", "Valeur invalide"),
                response.getBody().fieldErrors());
    }

    @Test
    void dtoInvalide_sansErreurDeChamp() {
        BindingResult result = new BeanPropertyBindingResult(new Object(), "dto");

        check(handler.handleValidation(validationException(result), request),
                HttpStatus.BAD_REQUEST, "Données invalides");
    }

    @Test
    void corpsIllisible_400() {
        check(handler.handleUnreadable(mock(HttpMessageNotReadableException.class), request),
                HttpStatus.BAD_REQUEST, "Corps de requête invalide");
    }

    @Test
    void mauvaisType_400() {
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getName()).thenReturn("id");

        check(handler.handleTypeMismatch(ex, request),
                HttpStatus.BAD_REQUEST, "Paramètre invalide : id");
    }

    @Test
    void parametreManquant_400() {
        check(handler.handleMissingParameter(
                        new MissingServletRequestParameterException("id", "Long"), request),
                HttpStatus.BAD_REQUEST, "Paramètre manquant : id");
    }

    @Test
    void partieManquante_400() {
        check(handler.handleMissingPart(new MissingServletRequestPartException("file"), request),
                HttpStatus.BAD_REQUEST, "Partie manquante : file");
    }

    @Test
    void accesRefuse_403() {
        check(handler.handleAccessDenied(new AccessDeniedException("interdit"), request),
                HttpStatus.FORBIDDEN, "interdit");
    }

    @Test
    void entiteIntrouvable_404() {
        check(handler.handleNotFound(new EntityNotFoundException("absent"), request),
                HttpStatus.NOT_FOUND, "absent");
    }

    @Test
    void urlInexistante_404() {
        check(handler.handleNoResource(mock(NoResourceFoundException.class), request),
                HttpStatus.NOT_FOUND, "Ressource introuvable");
    }

    @Test
    void methodeNonSupportee_405() {
        check(handler.handleMethodNotSupported(
                        new HttpRequestMethodNotSupportedException("PATCH"), request),
                HttpStatus.METHOD_NOT_ALLOWED, "Méthode HTTP non supportée : PATCH");
    }

    @Test
    void conflit_409() {
        check(handler.handleConflict(
                        new DataIntegrityViolationException("x", new RuntimeException("doublon")),
                        request),
                HttpStatus.CONFLICT,
                "Cette opération entre en conflit avec les données existantes");
    }

    @Test
    void fichierExpire_410() {
        check(handler.handleFileExpired(new FileExpiredException("expiré"), request),
                HttpStatus.GONE, "expiré");
    }

    @Test
    void fichierTropVolumineux_413() {
        check(handler.handleFileTooLarge(new MaxUploadSizeExceededException(100), request),
                HttpStatus.CONTENT_TOO_LARGE, "Le fichier dépasse la taille maximale autorisée");
    }

    @Test
    void erreurInattendue_500() {
        check(handler.handleGeneral(new Exception("détail interne"), request),
                HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    // ---------- Outils ----------

    private void check(ResponseEntity<ErrorResponse> response, HttpStatus status, String message) {
        assertEquals(status, response.getStatusCode());
        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.timestamp());
        assertEquals(status.value(), body.status());
        assertEquals(status.getReasonPhrase(), body.error());
        assertEquals(message, body.message());
        assertEquals("/files/1", body.path());
    }

    private ConstraintViolation<?> violation(String chemin, String message) {
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn(chemin);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn(message);
        return violation;
    }

    private MethodArgumentNotValidException validationException(BindingResult result) {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(result);
        return ex;
    }
}
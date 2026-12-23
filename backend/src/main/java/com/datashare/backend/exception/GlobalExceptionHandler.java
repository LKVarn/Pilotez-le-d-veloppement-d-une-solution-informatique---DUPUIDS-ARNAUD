package com.datashare.backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            Map<String, String> fieldErrors
    ) {}

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        return buildResponse(status, message, null, request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            Map<String, String> fieldErrors,
            HttpServletRequest request
    ) {
        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity.status(status).body(response);
    }

    // ---------------------------------------------------------------
    // 400 : requêtes invalides
    // ---------------------------------------------------------------

    // Données invalides (erreur levée volontairement par le code métier)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {
        log.warn("Requête invalide sur {} : {}",
                request.getRequestURI(), ex.getMessage());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request
        );
    }
    
 // Erreur 401 : identifiants incorrects
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request
    ) {
        log.warn("Échec d'authentification sur {}", request.getRequestURI());

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Identifiants incorrects",
                request
        );
    }

    // Validation des paramètres (@RequestParam, @PathVariable...)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String path = violation.getPropertyPath().toString();
            String field = path.substring(path.lastIndexOf('.') + 1);
            fieldErrors.putIfAbsent(field, violation.getMessage());
        }

        String message = fieldErrors.entrySet()
                .stream()
                .map(e -> e.getKey() + " : " + e.getValue())
                .findFirst()
                .orElse("Données invalides");

        log.warn("Validation échouée sur {} : {}",
                request.getRequestURI(), fieldErrors);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message,
                fieldErrors,
                request
        );
    }

    // Validation des DTO (@Valid sur @RequestBody)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> Objects.requireNonNullElse(
                                error.getDefaultMessage(), "Valeur invalide"),
                        (first, second) -> first,
                        LinkedHashMap::new
                ));

        String message = fieldErrors.entrySet()
                .stream()
                .map(e -> e.getKey() + " : " + e.getValue())
                .findFirst()
                .orElse("Données invalides");

        log.warn("Validation échouée sur {} : {}",
                request.getRequestURI(), fieldErrors);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message,
                fieldErrors,
                request
        );
    }

    // JSON mal formé ou type incorrect dans le corps de la requête
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        log.warn("Corps de requête illisible sur {} : {}",
                request.getRequestURI(), ex.getMessage());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Corps de requête invalide",
                request
        );
    }

    // Paramètre d'URL du mauvais type (ex. /files/abc au lieu d'un UUID)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        log.warn("Paramètre '{}' de type invalide sur {}",
                ex.getName(), request.getRequestURI());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Paramètre invalide : " + ex.getName(),
                request
        );
    }

    // Paramètre de requête manquant
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {
        log.warn("Paramètre '{}' manquant sur {}",
                ex.getParameterName(), request.getRequestURI());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Paramètre manquant : " + ex.getParameterName(),
                request
        );
    }

    // Partie multipart manquante (fréquent sur un upload de fichier)
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingPart(
            MissingServletRequestPartException ex,
            HttpServletRequest request
    ) {
        log.warn("Partie '{}' manquante sur {}",
                ex.getRequestPartName(), request.getRequestURI());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Partie manquante : " + ex.getRequestPartName(),
                request
        );
    }
    
 // Erreur 403 : accès refusé
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        log.warn("Accès refusé sur {} : {}", request.getRequestURI(), ex.getMessage());

        return buildResponse(
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                request
        );
    }

    // Erreur 404 : entité introuvable
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            EntityNotFoundException ex,
            HttpServletRequest request
    ) {
        log.warn("Ressource introuvable sur {} : {}",
                request.getRequestURI(), ex.getMessage());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    // Erreur 404 : URL inexistante (Spring 6.1+)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Ressource introuvable",
                request
        );
    }

    // Erreur 405 : méthode HTTP non supportée
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Méthode HTTP non supportée : " + ex.getMethod(),
                request
        );
    }

    // Erreur 409 : conflit
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        log.warn("Conflit de données sur {} : {}",
                request.getRequestURI(), ex.getMostSpecificCause().getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                "Cette opération entre en conflit avec les données existantes",
                request
        );
    }

       // Erreur 410 : fichier expiré
    @ExceptionHandler(FileExpiredException.class)
    public ResponseEntity<ErrorResponse> handleFileExpired(
            FileExpiredException ex,
            HttpServletRequest request
    ) {
        log.warn("Fichier expiré sur {} : {}",
                request.getRequestURI(), ex.getMessage());

        return buildResponse(
                HttpStatus.GONE,
                ex.getMessage(),
                request
        );
    }

    // Erreur 413 : fichier trop volumineux
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileTooLarge(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request
    ) {
        log.warn("Fichier trop volumineux sur {}", request.getRequestURI());

        return buildResponse(
                HttpStatus.CONTENT_TOO_LARGE,
                "Le fichier dépasse la taille maximale autorisée",
                request
        );
    }

    // Erreur 500 : toutes les autres erreurs
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Erreur inattendue sur {}", request.getRequestURI(), ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue",
                request
        );
    }
}
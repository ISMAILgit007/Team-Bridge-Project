package com.teambridge.teambridge_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 404 - Resource Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFound(
            ResourceNotFoundException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.NOT_FOUND,
                "Resource non trouvée",
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    // 400 - Business Rule Violation
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<Object> handleBusinessRule(
            BusinessRuleException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.BAD_REQUEST,
                "Règle métier violée",
                ex.getMessage(),
                request
        );

        if (ex.getRuleCode() != null) {
            body.put("ruleCode", ex.getRuleCode());
        }

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 409 - Email Already Exists
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Object> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.CONFLICT,
                "Conflit",
                ex.getMessage(),
                request
        );
        body.put("email", ex.getEmail());

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    // 401 - Invalid Credentials
    @ExceptionHandler({InvalidCredentialsException.class, BadCredentialsException.class})
    public ResponseEntity<Object> handleInvalidCredentials(
            RuntimeException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.UNAUTHORIZED,
                "Authentification échouée",
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    // 403 - Forbidden / Access Denied
    @ExceptionHandler({ForbiddenException.class, AccessDeniedException.class})
    public ResponseEntity<Object> handleForbidden(
            RuntimeException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.FORBIDDEN,
                "Accès interdit",
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    // 401 - Unauthorized
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorized(
            UnauthorizedException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.UNAUTHORIZED,
                "Non authentifié",
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    // 400 - Validation Error (Bean Validation)
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            org.springframework.http.HttpHeaders headers,
            HttpStatus status,
            WebRequest request) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.toList());

        Map<String, Object> body = createErrorBody(
                HttpStatus.BAD_REQUEST,
                "Erreur de validation",
                "Les données fournies sont invalides",
                request
        );
        body.put("errors", errors);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 400 - Invalid JSON Format
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            WebRequest request) {

        Map<String, Object> body = createErrorBody(
                HttpStatus.BAD_REQUEST,
                "Format JSON invalide",
                "Le corps de la requête est mal formé",
                request
        );

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 500 - All Other Exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGlobalException(
            Exception ex,
            WebRequest request) {

        // Log l'erreur complète pour le débogage
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur interne du serveur",
                "Une erreur inattendue s'est produite. Veuillez réessayer plus tard.",
                request
        );

        // En développement, on peut ajouter le message d'erreur réel
        // body.put("debug", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Méthodes utilitaires
    private Map<String, Object> createErrorBody(
            HttpStatus status,
            String error,
            String message,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", extractPath(request));

        return body;
    }

    private String extractPath(WebRequest request) {
        String description = request.getDescription(false);
        if (description != null && description.startsWith("uri=")) {
            return description.substring(4);
        }
        return description;
    }

    private String formatFieldError(FieldError fieldError) {
        String field = fieldError.getField();
        String message = fieldError.getDefaultMessage();
        return String.format("%s: %s", field, message);
    }
}
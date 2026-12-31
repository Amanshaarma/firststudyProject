package com.tms.Main.Expection;

import com.tms.Main.response.ApiResponsePattern;
import jakarta.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 400 Bad request JSON params or url passed
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleBadRequestException(BadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    // 400 - Malformed JSON / unreadable request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponsePattern.failure("Malformed request body" + ex.getMessage()));
    }

    // 400 - Wrong type for a path variable / query param (e.g. /vehicles/abc where id must be Long)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(ApiResponsePattern.failure("Invalid value for parameter: " + ex.getName()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleMissingParameter(
            MissingServletRequestParameterException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponsePattern.failure("Missing parameter: " + ex.getParameterName()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleNoResourceFound(
            NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponsePattern.failure("API endpoint not found: " + ex.getResourcePath()));
    }

    // Keeps the intended status: 400, 404, 409
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleResponseStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponsePattern.failure(ex.getReason()));
    }

    // 409 - two users updated the same record
    @ExceptionHandler({OptimisticLockingFailureException.class,
            jakarta.persistence.OptimisticLockException.class})
    public ResponseEntity<ApiResponsePattern<Object>> handleStaleData(Exception ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponsePattern.failure(
                        "This record was changed by someone else. Reload and try again"));
    }

    // 403 exception / access denied to perform a task
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleForbiddenException(ForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    // 404 - Not Found / Resource not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    // 404
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponsePattern<?>> handleNoHandlerFound(
            NoHandlerFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponsePattern.failure(
                        "API endpoint not found: " + ex.getRequestURL(),
                        null
                ));
    }

    // 405 - Wrong HTTP method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResponsePattern.failure("HTTP method not supported: " + ex.getMethod()));
    }

    // 409 - Conflict exception / Resource already exists / Any DB conflict
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleConflictException(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    // 409 - DB-level conflict (FK violation on delete, unique constraint on insert, etc.)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        String errorMessage = ex.getMostSpecificCause().getMessage();

        log.warn("Database integrity violation: {}", errorMessage);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponsePattern.failure(errorMessage));
    }

    // 422 - Business/semantic validation failure (syntactically valid request, invalid per business rules)
    @ExceptionHandler(UnprocessableContentException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleUnprocessableContentException(UnprocessableContentException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    // 422 - Business/semantic validation failure (syntactically valid request, invalid per business rules)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(ApiResponsePattern.failure(ex.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleValidation(ValidationException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(ApiResponsePattern.failure("Validation failed: " + ex.getMessage()));
    }

    // 422 - @Valid bean validation failures (e.g. required field empty)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponsePattern<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(ApiResponsePattern.failure("Validation failed", errors));
    }

    // 500 - Any unhandled exception. Never leak internal exception details to the client.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleGlobalException(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponsePattern.failure("An unexpected error occurred. Please try again later."));
    }

    // Constraint violation exception with custom status code
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponsePattern<Object>> handleConstraintViolationException(
            ConstraintViolationException ex) {

        return ResponseEntity
                .status(ex.getStatus())
                .body(ApiResponsePattern.failure(ex.getMessage()));
    }
}
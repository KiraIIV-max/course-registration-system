package com.courseregistration.grade.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                GlobalExceptionHandler.class
            );

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(

            ResponseStatusException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            exception.getStatusCode(),

            exception.getReason() == null
                ? "Request failed"
                : exception.getReason(),

            request,

            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(

            MethodArgumentNotValidException exception,

            HttpServletRequest request

    ) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->

                    fieldErrors.putIfAbsent(

                        error.getField(),

                        error.getDefaultMessage() == null
                            ? "Invalid value"
                            : error.getDefaultMessage()
                    )
                );

        return buildResponse(

            HttpStatus.BAD_REQUEST,

            "Validation failed",

            request,

            fieldErrors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidBody(

            HttpMessageNotReadableException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.BAD_REQUEST,

            "Invalid request body",

            request,

            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(

            MethodArgumentTypeMismatchException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.BAD_REQUEST,

            "Invalid parameter: " + exception.getName(),

            request,

            Map.of()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(

            IllegalArgumentException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.BAD_REQUEST,

            exception.getMessage() == null
                ? "Invalid request"
                : exception.getMessage(),

            request,

            Map.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseConflict(

            DataIntegrityViolationException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.CONFLICT,

            "Database constraint violation",

            request,

            Map.of()
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrentUpdate(

            OptimisticLockingFailureException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.CONFLICT,

            "Grade was modified concurrently. Retry the request",

            request,

            Map.of()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(

            AccessDeniedException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.FORBIDDEN,

            "Access denied",

            request,

            Map.of()
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(

            NoResourceFoundException exception,

            HttpServletRequest request

    ) {

        return buildResponse(

            HttpStatus.NOT_FOUND,

            "Resource not found",

            request,

            Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(

            Exception exception,

            HttpServletRequest request

    ) {

        logger.error(
            "Unexpected error: {}",
            exception.getClass().getSimpleName()
        );

        return buildResponse(

            HttpStatus.INTERNAL_SERVER_ERROR,

            "An unexpected error occurred",

            request,

            Map.of()
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(

            HttpStatusCode status,

            String message,

            HttpServletRequest request,

            Map<String, String> fieldErrors

    ) {

        HttpStatus resolvedStatus =
                HttpStatus.resolve(status.value());

        String error = resolvedStatus == null

                ? "HTTP Error"

                : resolvedStatus.getReasonPhrase();

        ErrorResponse response = new ErrorResponse(

            Instant.now(),

            status.value(),

            error,

            message,

            request.getRequestURI(),

            fieldErrors
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}

package com.example.demo.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.web.HttpRequestMethodNotSupportedException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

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

    // ==========================================
    // BUSINESS AND SERVICE EXCEPTIONS
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(

            ResponseStatusException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                exception.getStatusCode(),

                exception.getReason(),

                request,

                Map.of()
        );
    }

    // ==========================================
    // VALIDATION ERRORS
    // ==========================================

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

    // ==========================================
    // INVALID JSON
    // ==========================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(

            HttpMessageNotReadableException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.BAD_REQUEST,

                "Invalid or missing request body",

                request,

                Map.of()
        );
    }

    // ==========================================
    // INVALID PARAMETER TYPE
    // ==========================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(

            MethodArgumentTypeMismatchException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.BAD_REQUEST,

                "Invalid value for parameter: "
                        + exception.getName(),

                request,

                Map.of()
        );
    }

    // ==========================================
    // MISSING QUERY PARAMETER
    // ==========================================

    @ExceptionHandler(
            MissingServletRequestParameterException.class
    )
    public ResponseEntity<ErrorResponse> handleMissingParameter(

            MissingServletRequestParameterException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.BAD_REQUEST,

                "Missing required parameter: "
                        + exception.getParameterName(),

                request,

                Map.of()
        );
    }

    // ==========================================
    // DATABASE CONSTRAINT VIOLATION
    // ==========================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseConflict(

            DataIntegrityViolationException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.CONFLICT,

                "Enrollment database constraint violation",

                request,

                Map.of()
        );
    }

    // ==========================================
    // ACCESS DENIED
    // ==========================================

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

    // ==========================================
    // RESOURCE NOT FOUND
    // ==========================================

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(

            NoResourceFoundException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.NOT_FOUND,

                "Requested resource not found",

                request,

                Map.of()
        );
    }

    // ==========================================
    // UNSUPPORTED HTTP METHOD
    // ==========================================

    @ExceptionHandler(
            HttpRequestMethodNotSupportedException.class
    )
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(

            HttpRequestMethodNotSupportedException exception,

            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatus.METHOD_NOT_ALLOWED,

                "HTTP method is not supported",

                request,

                Map.of()
        );
    }

    // ==========================================
    // UNEXPECTED ERRORS
    // ==========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedError(

            Exception exception,

            HttpServletRequest request
    ) {

        logger.error(
                "Unexpected enrollment error at {}",
                request.getRequestURI(),
                exception
        );

        return buildResponse(

                HttpStatus.INTERNAL_SERVER_ERROR,

                "An unexpected server error occurred",

                request,

                Map.of()
        );
    }

    // ==========================================
    // BUILD STANDARD ERROR RESPONSE
    // ==========================================

    private ResponseEntity<ErrorResponse> buildResponse(

            HttpStatusCode status,

            String message,

            HttpServletRequest request,

            Map<String, String> fieldErrors
    ) {

        HttpStatus httpStatus =
                HttpStatus.resolve(status.value());

        String error = httpStatus != null
                ? httpStatus.getReasonPhrase()
                : "HTTP Error";

        ErrorResponse response =
                new ErrorResponse(

                        Instant.now(),

                        status.value(),

                        error,

                        message == null ? error : message,

                        request.getRequestURI(),

                        fieldErrors
                );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}

package com.commercesystem.common.exception;

import com.commercesystem.common.dto.ApiResponse;
import com.commercesystem.common.dto.ValidationError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>>
    handleResourceNotFound(
            ResourceNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        new ApiResponse<>(
                                false,
                                ex.getMessage(),
                                null
                        )
                );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>>
    handleBusinessException(
            BusinessException ex) {

        return ResponseEntity.badRequest()
                .body(
                        new ApiResponse<>(
                                false,
                                ex.getMessage(),
                                null
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<ValidationError>>>
    handleValidationException(
            MethodArgumentNotValidException ex) {

        List<ValidationError> errors =
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error ->
                                new ValidationError(
                                        error.getField(),
                                        error.getDefaultMessage()))
                        .toList();

        return ResponseEntity.badRequest()
                .body(
                        new ApiResponse<>(
                                false,
                                "Validation failed",
                                errors
                        )
                );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<List<ValidationError>>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        List<ValidationError> errors = List.of(
                new ValidationError(
                        ex.getName(),
                        "Invalid value '" + ex.getValue()
                                + "'. Expected type: "
                                + ex.getRequiredType().getSimpleName()
                )
        );

        return ResponseEntity.badRequest().body(
                new ApiResponse<>(
                        false,
                        "Invalid request parameter",
                        errors
                )
        );
    }

}

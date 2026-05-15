package com.example.ems.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException exception, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildApiError(HttpStatus.NOT_FOUND, exception.getMessage(), request.getRequestURI(), Map.of());
        }
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        model.addAttribute("error", "Not Found");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler({DuplicateResourceException.class, BusinessException.class})
    public Object handleBadRequest(RuntimeException exception, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildApiError(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI(), Map.of());
        }
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Bad Request");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Object handleValidationExceptions(Exception exception, HttpServletRequest request, Model model) {
        Map<String, String> validationErrors = new LinkedHashMap<>();

        if (exception instanceof MethodArgumentNotValidException methodArgumentNotValidException) {
            methodArgumentNotValidException.getBindingResult().getFieldErrors()
                    .forEach(error -> validationErrors.put(error.getField(), error.getDefaultMessage()));
        } else if (exception instanceof BindException bindException) {
            bindException.getBindingResult().getFieldErrors()
                    .forEach(error -> validationErrors.put(error.getField(), error.getDefaultMessage()));
        }

        if (isApiRequest(request)) {
            return buildApiError(HttpStatus.BAD_REQUEST, "Validation failed.", request.getRequestURI(), validationErrors);
        }

        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Validation Error");
        model.addAttribute("message", "Please review the submitted form.");
        model.addAttribute("validationErrors", validationErrors);
        return "error";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Object handleConstraintViolation(ConstraintViolationException exception, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildApiError(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI(), Map.of());
        }
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Validation Error");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception exception, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildApiError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.", request.getRequestURI(), Map.of());
        }
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("error", "Internal Server Error");
        model.addAttribute("message", "An unexpected error occurred while processing your request.");
        return "error";
    }

    private ResponseEntity<ApiError> buildApiError(HttpStatus status, String message, String path, Map<String, String> validationErrors) {
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                validationErrors
        );
        return ResponseEntity.status(status).body(apiError);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }
}

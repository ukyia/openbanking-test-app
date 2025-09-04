package com.openbanking.testapp.advice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.StringUtils;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail onValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setDetail("Request body contains invalid fields");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of(
                        "field", fe.getField(),
                        "rejectedValue", String.valueOf(fe.getRejectedValue()),
                        "message", fe.getDefaultMessage()
                ))
                .toList());
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail onConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Constraint violation");
        pd.setDetail("One or more request parameters are invalid");
        pd.setProperty("errors", ex.getConstraintViolations().stream()
                .map(cv -> Map.of(
                        "property", cv.getPropertyPath().toString(),
                        "invalidValue", String.valueOf(cv.getInvalidValue()),
                        "message", cv.getMessage()
                ))
                .toList());
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail onUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Malformed request");
        pd.setDetail("Request body is missing or cannot be parsed");
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ProblemDetail onMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Missing parameter");
        pd.setDetail("Required parameter '%s' is missing".formatted(ex.getParameterName()));
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, ConversionFailedException.class})
    ProblemDetail onTypeMismatch(Exception ex, HttpServletRequest req) {
        String param = (ex instanceof MethodArgumentTypeMismatchException m) ? m.getName() : "parameter";
        String expected = (ex instanceof MethodArgumentTypeMismatchException m && m.getRequiredType() != null)
                ? m.getRequiredType().getSimpleName() : null;
        Object value = (ex instanceof MethodArgumentTypeMismatchException m2) ? m2.getValue() : null;

        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Type mismatch");
        pd.setDetail("Invalid value for parameter '%s'".formatted(param));
        if (expected != null) pd.setProperty("expectedType", expected);
        if (value != null) pd.setProperty("invalidValue", String.valueOf(value));
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail onAuth(AuthenticationException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        pd.setTitle("Unauthorized");
        pd.setDetail("Authentication is required to access this resource");
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail onAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        pd.setTitle("Forbidden");
        pd.setDetail("You don't have permission to access this resource");
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    ProblemDetail onNotFound(Exception ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("Not Found");
        pd.setDetail("Resource not found");
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ProblemDetail onMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.METHOD_NOT_ALLOWED);
        pd.setTitle("Method not allowed");
        pd.setDetail("HTTP method is not supported for this endpoint");
        if (ex.getSupportedHttpMethods() != null) {
            pd.setProperty("allowed", ex.getSupportedHttpMethods());
        }
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail onDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Conflict");
        pd.setDetail("Data integrity constraint violated");
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail onResponseStatus(ResponseStatusException ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(ex.getStatusCode());
        pd.setTitle(StringUtils.hasText(ex.getReason()) ? ex.getReason() : ex.getStatusCode().toString());
        setInstance(pd, req);
        return pd;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail onAny(Exception ex, HttpServletRequest req) {
        var pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Internal error");
        pd.setDetail("Unexpected error occurred. Please contact support if the issue persists.");
        setInstance(pd, req);
        return pd;
    }

    private static void setInstance(ProblemDetail pd, HttpServletRequest req) {
        if (pd != null && req != null) {
            pd.setInstance(URI.create(req.getRequestURI()));
        }
    }
}
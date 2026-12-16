package ku.restaurant.controller;

import io.jsonwebtoken.JwtException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ku.restaurant.security.SecurityConfig;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

// Lab 4 + Lab 5: one place that turns exceptions into HTTP responses (and logs them)
@ControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        logger.error("JSON Input Error: {}", errors);

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundExceptions(
            EntityNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<String> handleEntityExistsExceptions(
            EntityExistsException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentialsExceptions(
            BadCredentialsException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    // e.g. GET /api/restaurants?sortBy=foo
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<String> handlePropertyReferenceExceptions(
            PropertyReferenceException ex) {
        logger.warn("Invalid sort field: {}", ex.getPropertyName());
        return new ResponseEntity<>("Invalid sort field: " + ex.getPropertyName(),
                HttpStatus.BAD_REQUEST);
    }

    // Assignment 2: JWT errors that JwtUtil now throws, forwarded here by the auth
    // filters. The detail goes to the log; the client gets a generic message, and
    // the bad cookie is cleared so the browser stops sending it.
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<String> handleJwtExceptions(JwtException ex) {
        logger.warn("Rejected JWT [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return invalidToken();
    }

    // A valid token whose user no longer exists
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<String> handleUsernameNotFoundExceptions(
            UsernameNotFoundException ex) {
        logger.warn("Rejected JWT [user not found]: {}", ex.getMessage());
        return invalidToken();
    }

    private ResponseEntity<String> invalidToken() {
        ResponseCookie cleared = ResponseCookie.from(SecurityConfig.AUTH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body("Invalid or expired token");
    }
}

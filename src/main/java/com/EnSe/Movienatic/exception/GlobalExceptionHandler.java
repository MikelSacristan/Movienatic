package com.EnSe.Movienatic.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;

// Un único punto donde todas las excepciones se convierten en respuesta JSON.
// Así los controllers no necesitan try/catch y todos los errores salen con la
// misma forma: { "status": ..., "error": ..., "message": ... }
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 409: registro de un usuario que ya existe
    @ExceptionHandler(DuplicatedUserException.class)
    public ResponseEntity<Map<String, Object>> usuarioDuplicado(DuplicatedUserException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    // 404: recurso que no existe
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> usuarioNoEncontrado(UserNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 401: login con credenciales incorrectas
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> credencialesIncorrectas(AuthenticationException e) {
        return error(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    // 403: el usuario autenticado intenta modificar recursos de otro usuario
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> accesoDenegado(AccessDeniedException e) {
        return error(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // 404: usuario que se intenta dejar de seguir no está en la lista de seguidos
    @ExceptionHandler(FollowingUserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> followingUserNotFound(FollowingUserNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 400: fallos de @Valid (@NotBlank, @Email...) en el body de la petición.
    // Spring lanza esta excepción automáticamente; aquí la traducimos a un
    // mensaje legible campo por campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return error(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 400: fallos de validación en entidades (por ejemplo @Step en Review o Movie)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> violacion(ConstraintViolationException e) {
        String mensaje = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
        return error(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 404: película no encontrada
    @ExceptionHandler(MovieNotFoundException.class)
    public ResponseEntity<Map<String, Object>> movieNotFound(MovieNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 404: película pendiente no encontrada para ese usuario
    @ExceptionHandler(PendingMovieNotFoundException.class)
    public ResponseEntity<Map<String, Object>> pendingMovieNotFound(PendingMovieNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 404: película favorita no encontrada para ese usuario
    @ExceptionHandler(FavoriteMovieNotFoundException.class)
    public ResponseEntity<Map<String, Object>> favoriteMovieNotFound(FavoriteMovieNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 404: lista no encontrada
    @ExceptionHandler(ListNotFoundException.class)
    public ResponseEntity<Map<String, Object>> listNotFound(ListNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 403: intenta modificar o borrar una reseña que no es suya
    @ExceptionHandler(ReviewNotOwnedException.class)
    public ResponseEntity<Map<String, Object>> reviewNotOwned(ReviewNotOwnedException e) {
        return error(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // 404: review que no existe
    @ExceptionHandler(ReviewNotFoundException.class)
    public ResponseEntity<Map<String, Object>> reviewNotFound(ReviewNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 409: review que ya existe
    @ExceptionHandler(ReviewAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> reviewAlreadyExists(ReviewAlreadyExistsException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    // 429: demasiadas request
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> reviewAlreadyExists(RateLimitExceededException e) {
        return error(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    // Forma común de respuesta de error
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}

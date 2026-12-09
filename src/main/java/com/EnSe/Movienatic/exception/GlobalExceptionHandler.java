package com.EnSe.Movienatic.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import jakarta.validation.ConstraintViolationException;

// Un único punto donde todas las excepciones se convierten en respuesta JSON.
// Así los controllers no necesitan try/catch y todos los errores salen con la
// misma forma: { "status": ..., "error": ..., "message": ... }
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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
    // ResponseEntityExceptionHandler ya captura esta excepción; sobrescribimos
    // su tratamiento para devolver el mismo formato que el resto de errores.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(status).headers(headers).body(errorBody(status, mensaje));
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

    // Errores estándar de Spring MVC (405 método no permitido, 415 formato no
    // soportado, 400 JSON mal formado, 404 ruta inexistente...). Los traducimos
    // también al formato común en vez de dejar el JSON por defecto de Spring.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        String message = ex.getMessage() != null ? ex.getMessage() : reasonPhrase(statusCode);
        return ResponseEntity.status(statusCode).headers(headers).body(errorBody(statusCode, message));
    }

    // 500: cualquier excepción no controlada. Se registra completa en el log,
    // pero al cliente no se le enseña el detalle interno (podría filtrar
    // información de la base de datos o de la implementación).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> errorNoControlado(Exception e) {
        log.error("Excepción no controlada", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    // Forma común de respuesta de error
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(errorBody(status, message));
    }

    private Map<String, Object> errorBody(HttpStatusCode status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", reasonPhrase(status));
        body.put("message", message);
        return body;
    }

    private String reasonPhrase(HttpStatusCode status) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        return resolved != null ? resolved.getReasonPhrase() : "Error";
    }
}

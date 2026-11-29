package vet_pokemon.vet_backend.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

/**
 * Atrapa las excepciones de todos los controllers y las convierte en una respuesta
 * JSON con código HTTP y mensaje, para que el frontend sepa qué pasó.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // 404: el registro no existe
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> noEncontrado(RecursoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), new HashMap<>());
    }

    // 409: el registro ya existe
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorRespuesta> conflicto(ConflictoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage(), new HashMap<>());
    }

    // 409: la base de datos rechazó la operación (duplicado, registro en uso o relación inexistente)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> integridad(DataIntegrityViolationException e) {
        return responder(HttpStatus.CONFLICT,
                "No se pudo completar la operación: el registro está duplicado, está siendo usado por otros registros o hace referencia a uno que no existe",
                new HashMap<>());
    }

    // 400: falló @Valid en el cuerpo de la petición
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la petición", errores);
    }

    // 400: falló una validación al guardar (por ejemplo la URL de una imagen dentro de un producto)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorRespuesta> restricciones(ConstraintViolationException e) {
        return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la petición", mapa(e));
    }

    // Lo mismo, pero cuando Spring envuelve el error al cerrar la transacción
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ErrorRespuesta> transaccion(TransactionSystemException e) {
        if (e.getRootCause() instanceof ConstraintViolationException cve) {
            return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la petición", mapa(cve));
        }
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al guardar los datos", new HashMap<>());
    }

    // 400: el JSON viene mal escrito o con tipos incorrectos
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> jsonInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", new HashMap<>());
    }

    private Map<String, String> mapa(ConstraintViolationException e) {
        Map<String, String> errores = new HashMap<>();
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            errores.put(v.getPropertyPath().toString(), v.getMessage());
        }
        return errores;
    }

    private ResponseEntity<ErrorRespuesta> responder(HttpStatus status, String mensaje, Map<String, String> errores) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorRespuesta(status.value(), mensaje, errores));
    }
}

package vet_pokemon.vet_backend.exception;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Cuerpo JSON que recibe el frontend cuando algo sale mal. */
@Data
@AllArgsConstructor
public class ErrorRespuesta {
    private int status;                  // código HTTP (404, 409, 400...)
    private String mensaje;              // texto que se puede mostrar al usuario
    private Map<String, String> errores; // campo -> mensaje (solo cuando falla la validación)
}

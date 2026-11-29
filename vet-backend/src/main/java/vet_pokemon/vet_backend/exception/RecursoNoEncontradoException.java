package vet_pokemon.vet_backend.exception;

/** Se lanza cuando un registro no existe. ApiExceptionHandler la responde con 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

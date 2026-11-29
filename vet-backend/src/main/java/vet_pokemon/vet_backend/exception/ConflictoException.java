package vet_pokemon.vet_backend.exception;

/** Se lanza cuando algo ya existe (ej: nombre repetido). ApiExceptionHandler la responde con 409. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

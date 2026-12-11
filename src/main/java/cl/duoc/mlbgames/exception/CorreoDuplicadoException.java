package cl.duoc.mlbgames.exception;

// Registro con un correo que ya existe (responde 409 Conflict).
public class CorreoDuplicadoException extends RuntimeException {

    public CorreoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}

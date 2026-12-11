package cl.duoc.mlbgames.exception;

// Login con correo o contraseña incorrectos (responde 401).
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}

package cl.duoc.mlbgames.exception;

// Se lanza cuando los datos tienen el formato correcto pero rompen una regla de la tienda
// (por ejemplo: no hay stock suficiente o la oferta es mayor que el precio). Responde 400.
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}

package cl.duoc.mlbgames.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

// Forma única de todas las respuestas de error de la API.
// Ej: { "estado": 400, "mensaje": "Datos inválidos", "errores": { "precio": "El precio debe ser mayor que 0." } }
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorRespuesta(int estado, String mensaje, Map<String, String> errores, LocalDateTime fecha) {

    public static ErrorRespuesta de(int estado, String mensaje) {
        return new ErrorRespuesta(estado, mensaje, null, LocalDateTime.now());
    }

    public static ErrorRespuesta conErrores(int estado, String mensaje, Map<String, String> errores) {
        return new ErrorRespuesta(estado, mensaje, errores, LocalDateTime.now());
    }
}

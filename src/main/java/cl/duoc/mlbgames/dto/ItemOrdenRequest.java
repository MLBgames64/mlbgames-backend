package cl.duoc.mlbgames.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Un producto del carrito: solo el id y la cantidad.
// El precio NO viene del frontend: el backend lo lee de la base de datos (así nadie puede cambiarlo).
public record ItemOrdenRequest(
        @NotNull(message = "El id del juego es obligatorio.") Long juegoId,
        @NotNull(message = "La cantidad es obligatoria.")
        @Min(value = 1, message = "La cantidad mínima es 1.") Integer cantidad) {
}

package cl.duoc.mlbgames.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

// Lo que manda el checkout al pagar.
// simularError = true -> la orden queda FALLIDA (pago simulado para la demo).
public record OrdenRequest(
        @NotNull(message = "Los datos del cliente son obligatorios.") @Valid ClienteDTO cliente,
        @NotNull(message = "La dirección es obligatoria.") @Valid DireccionDTO direccion,
        @NotEmpty(message = "El carrito está vacío.") List<@Valid ItemOrdenRequest> items,
        boolean simularError) {
}

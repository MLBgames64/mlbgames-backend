package cl.duoc.mlbgames.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensajeContactoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.") String nombre,
        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.") String correo,
        @NotBlank(message = "El mensaje es obligatorio.")
        @Size(max = 500, message = "El mensaje no puede superar los 500 caracteres.") String mensaje) {
}

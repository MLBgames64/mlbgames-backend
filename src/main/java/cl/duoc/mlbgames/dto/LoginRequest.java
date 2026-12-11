package cl.duoc.mlbgames.dto;

import jakarta.validation.constraints.NotBlank;

// Lo que manda el frontend al iniciar sesión.
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio.") String correo,
        @NotBlank(message = "La contraseña es obligatoria.") String password) {
}

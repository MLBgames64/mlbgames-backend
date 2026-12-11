package cl.duoc.mlbgames.dto;

import jakarta.validation.constraints.NotBlank;

public record DireccionDTO(
        @NotBlank(message = "La calle es obligatoria.") String calle,
        String departamento,
        @NotBlank(message = "La región es obligatoria.") String region,
        @NotBlank(message = "La comuna es obligatoria.") String comuna,
        String indicaciones) {
}

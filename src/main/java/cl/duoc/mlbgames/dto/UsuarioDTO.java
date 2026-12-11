package cl.duoc.mlbgames.dto;

import cl.duoc.mlbgames.model.Usuario;
import java.time.LocalDateTime;

// Lo que la API devuelve de un usuario. NO incluye la contraseña.
// El rol va en minúscula ("admin" / "cliente") porque así lo usa el frontend.
public record UsuarioDTO(Long id, String nombre, String apellidos, String correo, String rol,
                         LocalDateTime fechaRegistro) {

    public static UsuarioDTO desde(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getRol().name().toLowerCase(),
                usuario.getFechaRegistro());
    }
}

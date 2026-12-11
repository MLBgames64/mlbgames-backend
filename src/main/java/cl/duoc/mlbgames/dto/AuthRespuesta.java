package cl.duoc.mlbgames.dto;

// Respuesta del login: el token JWT y los datos del usuario.
public record AuthRespuesta(String token, UsuarioDTO usuario) {
}

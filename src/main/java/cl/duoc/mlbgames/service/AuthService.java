package cl.duoc.mlbgames.service;

import cl.duoc.mlbgames.dto.AuthRespuesta;
import cl.duoc.mlbgames.dto.LoginRequest;
import cl.duoc.mlbgames.dto.RegistroRequest;
import cl.duoc.mlbgames.dto.UsuarioDTO;
import cl.duoc.mlbgames.exception.CorreoDuplicadoException;
import cl.duoc.mlbgames.exception.CredencialesInvalidasException;
import cl.duoc.mlbgames.exception.RecursoNoEncontradoException;
import cl.duoc.mlbgames.model.Rol;
import cl.duoc.mlbgames.model.Usuario;
import cl.duoc.mlbgames.repository.UsuarioRepository;
import cl.duoc.mlbgames.security.JwtService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Crea una cuenta nueva siempre con rol CLIENTE (nadie puede registrarse como admin).
    @Transactional
    public UsuarioDTO registrar(RegistroRequest datos) {
        String correo = normalizar(datos.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException("Ya existe una cuenta con ese correo.");
        }

        Usuario nuevo = Usuario.builder()
                .nombre(datos.nombre().trim())
                .apellidos(datos.apellidos().trim())
                .correo(correo)
                .password(passwordEncoder.encode(datos.password())) // se guarda el hash, no la contraseña
                .rol(Rol.CLIENTE)
                .fechaRegistro(LocalDateTime.now())
                .build();

        return UsuarioDTO.desde(usuarioRepository.save(nuevo));
    }

    // Revisa correo y contraseña. Si están bien, devuelve un token JWT firmado.
    @Transactional(readOnly = true)
    public AuthRespuesta login(LoginRequest datos) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(datos.correo()))
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos."));

        // matches compara la contraseña escrita con el hash guardado.
        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos.");
        }

        return new AuthRespuesta(jwtService.generarToken(usuario), UsuarioDTO.desde(usuario));
    }

    // Datos del usuario dueño del token (el frontend lo usa para revalidar la sesión al recargar).
    @Transactional(readOnly = true)
    public UsuarioDTO perfil(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(UsuarioDTO::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    private String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}

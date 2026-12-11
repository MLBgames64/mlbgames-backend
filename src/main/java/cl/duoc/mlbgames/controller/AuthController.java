package cl.duoc.mlbgames.controller;

import cl.duoc.mlbgames.dto.AuthRespuesta;
import cl.duoc.mlbgames.dto.LoginRequest;
import cl.duoc.mlbgames.dto.RegistroRequest;
import cl.duoc.mlbgames.dto.UsuarioDTO;
import cl.duoc.mlbgames.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /api/auth/registro -> 201 con el usuario creado (sin contraseña)
    @PostMapping("/registro")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(datos));
    }

    // POST /api/auth/login -> { token, usuario }
    @PostMapping("/login")
    public AuthRespuesta login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    // GET /api/auth/yo -> el usuario dueño del token (requiere sesión)
    @GetMapping("/yo")
    public UsuarioDTO yo(Authentication autenticacion) {
        return authService.perfil(autenticacion.getName());
    }
}

package cl.duoc.mlbgames.service;

import cl.duoc.mlbgames.dto.UsuarioDTO;
import cl.duoc.mlbgames.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    // Se devuelven DTOs: la contraseña (hash) nunca sale de la API.
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioDTO::desde).toList();
    }
}

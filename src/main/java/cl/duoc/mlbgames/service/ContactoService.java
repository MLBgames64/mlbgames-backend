package cl.duoc.mlbgames.service;

import cl.duoc.mlbgames.dto.MensajeContactoRequest;
import cl.duoc.mlbgames.model.MensajeContacto;
import cl.duoc.mlbgames.repository.MensajeContactoRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactoService {

    private final MensajeContactoRepository mensajeContactoRepository;

    @Transactional
    public MensajeContacto guardar(MensajeContactoRequest datos) {
        MensajeContacto mensaje = MensajeContacto.builder()
                .nombre(datos.nombre().trim())
                .correo(datos.correo().trim().toLowerCase())
                .mensaje(datos.mensaje().trim())
                .fecha(LocalDateTime.now())
                .build();
        return mensajeContactoRepository.save(mensaje);
    }

    @Transactional(readOnly = true)
    public List<MensajeContacto> listar() {
        return mensajeContactoRepository.findAllByOrderByFechaDesc();
    }
}

package cl.duoc.mlbgames.controller;

import cl.duoc.mlbgames.dto.MensajeContactoRequest;
import cl.duoc.mlbgames.model.MensajeContacto;
import cl.duoc.mlbgames.service.ContactoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contactos")
@RequiredArgsConstructor
public class ContactoController {

    private final ContactoService contactoService;

    // POST /api/contactos -> público (formulario de contacto)
    @PostMapping
    public ResponseEntity<MensajeContacto> enviar(@Valid @RequestBody MensajeContactoRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactoService.guardar(datos));
    }

    // GET /api/contactos -> solo ADMIN
    @GetMapping
    public List<MensajeContacto> listar() {
        return contactoService.listar();
    }
}

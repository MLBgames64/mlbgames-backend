package cl.duoc.mlbgames.controller;

import cl.duoc.mlbgames.dto.OrdenDTO;
import cl.duoc.mlbgames.dto.OrdenRequest;
import cl.duoc.mlbgames.service.OrdenService;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    // POST /api/ordenes -> crea la compra del usuario con sesión (cualquier rol)
    @PostMapping
    public ResponseEntity<OrdenDTO> crear(@Valid @RequestBody OrdenRequest datos, Authentication autenticacion) {
        OrdenDTO orden = ordenService.crear(datos, autenticacion.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(orden);
    }

    // GET /api/ordenes -> todas las órdenes (solo ADMIN)
    @GetMapping
    public List<OrdenDTO> listarTodas() {
        return ordenService.listarTodas();
    }

    // GET /api/ordenes/mias -> las compras del usuario con sesión
    @GetMapping("/mias")
    public List<OrdenDTO> mias(Authentication autenticacion) {
        return ordenService.listarDeUsuario(autenticacion.getName());
    }
}

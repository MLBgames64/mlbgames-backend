package cl.duoc.mlbgames.controller;

import cl.duoc.mlbgames.model.Juego;
import cl.duoc.mlbgames.service.JuegoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// CRUD de juegos.  GET = público.  POST / PUT / DELETE = solo ADMIN (lo controla SecurityConfig).
@RestController
@RequestMapping("/api/juegos")
@RequiredArgsConstructor
public class JuegoController {

    private final JuegoService juegoService;

    // READ: GET /api/juegos
    @GetMapping
    public List<Juego> listar() {
        return juegoService.listar();
    }

    // GET /api/juegos/ofertas
    @GetMapping("/ofertas")
    public List<Juego> ofertas() {
        return juegoService.listarOfertas();
    }

    // GET /api/juegos/categorias
    @GetMapping("/categorias")
    public List<String> categorias() {
        return juegoService.listarCategorias();
    }

    // GET /api/juegos/criticos?limite=5  (solo ADMIN)
    @GetMapping("/criticos")
    public List<Juego> criticos(@RequestParam(name = "limite", defaultValue = "5") int limite) {
        return juegoService.listarCriticos(limite);
    }

    // READ: GET /api/juegos/3
    @GetMapping("/{id}")
    public Juego obtener(@PathVariable("id") Long id) {
        return juegoService.obtener(id);
    }

    // CREATE: POST /api/juegos  -> 201 Created
    @PostMapping
    public ResponseEntity<Juego> crear(@Valid @RequestBody Juego juego) {
        return ResponseEntity.status(HttpStatus.CREATED).body(juegoService.crear(juego));
    }

    // UPDATE: PUT /api/juegos/3
    @PutMapping("/{id}")
    public Juego actualizar(@PathVariable("id") Long id, @Valid @RequestBody Juego juego) {
        return juegoService.actualizar(id, juego);
    }

    // DELETE: DELETE /api/juegos/3  -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        juegoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

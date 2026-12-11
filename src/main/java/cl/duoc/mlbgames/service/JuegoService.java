package cl.duoc.mlbgames.service;

import cl.duoc.mlbgames.exception.RecursoNoEncontradoException;
import cl.duoc.mlbgames.exception.ReglaNegocioException;
import cl.duoc.mlbgames.model.Juego;
import cl.duoc.mlbgames.repository.JuegoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Capa de servicio: aquí va la lógica de negocio del catálogo.
// El controlador solo recibe la petición y llama a estos métodos.
@Service
@RequiredArgsConstructor // Lombok genera el constructor para inyectar el repositorio
public class JuegoService {

    private final JuegoRepository juegoRepository;

    @Transactional(readOnly = true)
    public List<Juego> listar() {
        return juegoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Juego obtener(Long id) {
        return juegoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un juego con id " + id + "."));
    }

    @Transactional(readOnly = true)
    public List<Juego> listarOfertas() {
        return juegoRepository.findByPrecioOfertaIsNotNull();
    }

    @Transactional(readOnly = true)
    public List<Juego> listarCriticos(int limite) {
        return juegoRepository.findByStockLessThanEqual(limite);
    }

    @Transactional(readOnly = true)
    public List<String> listarCategorias() {
        return juegoRepository.findCategorias();
    }

    @Transactional
    public Juego crear(Juego datos) {
        validarOferta(datos);
        datos.setId(null); // el id lo genera la base de datos
        return juegoRepository.save(datos);
    }

    @Transactional
    public Juego actualizar(Long id, Juego datos) {
        Juego existente = obtener(id);
        validarOferta(datos);

        existente.setNombre(datos.getNombre());
        existente.setPrecio(datos.getPrecio());
        existente.setPrecioOferta(datos.getPrecioOferta());
        existente.setImagen(datos.getImagen());
        existente.setCategoria(datos.getCategoria());
        existente.setStock(datos.getStock());
        existente.setDescripcion(datos.getDescripcion());

        return juegoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Juego existente = obtener(id); // si no existe, lanza 404
        juegoRepository.delete(existente);
    }

    // Regla de negocio: la oferta tiene que ser más barata que el precio normal.
    private void validarOferta(Juego juego) {
        if (juego.getPrecioOferta() != null && juego.getPrecio() != null
                && juego.getPrecioOferta() >= juego.getPrecio()) {
            throw new ReglaNegocioException("El precio de oferta debe ser menor que el precio normal.");
        }
    }
}

package cl.duoc.mlbgames.repository;

import cl.duoc.mlbgames.model.Juego;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

// JpaRepository ya trae findAll, findById, save, deleteById, count, etc.
// Los métodos de abajo son "consultas derivadas": Spring arma el SQL leyendo el nombre del método.
public interface JuegoRepository extends JpaRepository<Juego, Long> {

    // SELECT * FROM juegos WHERE precio_oferta IS NOT NULL
    List<Juego> findByPrecioOfertaIsNotNull();

    // SELECT * FROM juegos WHERE stock <= ?
    List<Juego> findByStockLessThanEqual(Integer limite);

    // Consulta JPQL escrita a mano: las categorías sin repetir.
    @Query("SELECT DISTINCT j.categoria FROM Juego j ORDER BY j.categoria")
    List<String> findCategorias();
}

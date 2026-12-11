package cl.duoc.mlbgames.repository;

import cl.duoc.mlbgames.model.Orden;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    // Todas las órdenes, de la más nueva a la más antigua (panel admin).
    List<Orden> findAllByOrderByFechaDesc();

    // Las órdenes de un usuario (mis compras).
    List<Orden> findByUsuarioCorreoOrderByFechaDesc(String correo);

    // Cuántas órdenes hay con un prefijo: sirve para numerar "#AAAAMMDD-001", "-002", ...
    long countByNumeroStartingWith(String prefijo);
}

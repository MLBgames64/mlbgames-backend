package cl.duoc.mlbgames.service;

import cl.duoc.mlbgames.dto.ClienteDTO;
import cl.duoc.mlbgames.dto.DireccionDTO;
import cl.duoc.mlbgames.dto.ItemOrdenRequest;
import cl.duoc.mlbgames.dto.OrdenDTO;
import cl.duoc.mlbgames.dto.OrdenRequest;
import cl.duoc.mlbgames.exception.RecursoNoEncontradoException;
import cl.duoc.mlbgames.exception.ReglaNegocioException;
import cl.duoc.mlbgames.model.DatosCliente;
import cl.duoc.mlbgames.model.DetalleOrden;
import cl.duoc.mlbgames.model.Direccion;
import cl.duoc.mlbgames.model.EstadoOrden;
import cl.duoc.mlbgames.model.Juego;
import cl.duoc.mlbgames.model.Orden;
import cl.duoc.mlbgames.model.Usuario;
import cl.duoc.mlbgames.repository.JuegoRepository;
import cl.duoc.mlbgames.repository.OrdenRepository;
import cl.duoc.mlbgames.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private static final DateTimeFormatter FORMATO_NUMERO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrdenRepository ordenRepository;
    private final JuegoRepository juegoRepository;
    private final UsuarioRepository usuarioRepository;

    // Crea la orden del usuario que tiene la sesión iniciada.
    // @Transactional: si algo falla a la mitad (ej: falta stock del 2° juego), no se guarda NADA.
    @Transactional
    public OrdenDTO crear(OrdenRequest datos, String correoUsuario) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        LocalDateTime ahora = LocalDateTime.now();
        EstadoOrden estado = datos.simularError() ? EstadoOrden.FALLIDA : EstadoOrden.PAGADA;

        Orden orden = Orden.builder()
                .numero(generarNumero(ahora))
                .fecha(ahora)
                .estado(estado)
                .cliente(aDatosCliente(datos.cliente()))
                .direccion(aDireccion(datos.direccion()))
                .usuario(usuario)
                .build();

        int total = 0;
        for (ItemOrdenRequest item : datos.items()) {
            Juego juego = juegoRepository.findById(item.juegoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "El juego con id " + item.juegoId() + " ya no existe."));

            if (juego.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("No hay stock suficiente de \"" + juego.getNombre()
                        + "\". Disponible: " + juego.getStock() + ".");
            }

            // El precio se toma de la BD (oferta si tiene), nunca del frontend.
            int precio = juego.getPrecioOferta() != null ? juego.getPrecioOferta() : juego.getPrecio();

            DetalleOrden detalle = DetalleOrden.builder()
                    .juegoId(juego.getId())
                    .nombreJuego(juego.getNombre())
                    .precioUnitario(precio)
                    .cantidad(item.cantidad())
                    .build();
            orden.agregarDetalle(detalle);
            total += detalle.getSubtotal();

            // Solo si el pago sale bien se descuenta el stock.
            if (estado == EstadoOrden.PAGADA) {
                juego.setStock(juego.getStock() - item.cantidad());
            }
        }
        orden.setTotal(total);

        return OrdenDTO.desde(ordenRepository.save(orden));
    }

    @Transactional(readOnly = true)
    public List<OrdenDTO> listarTodas() {
        return ordenRepository.findAllByOrderByFechaDesc().stream().map(OrdenDTO::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenDTO> listarDeUsuario(String correo) {
        return ordenRepository.findByUsuarioCorreoOrderByFechaDesc(correo).stream().map(OrdenDTO::desde).toList();
    }

    // "#20261210-001", "#20261210-002"... el contador vuelve a 001 cada día.
    private String generarNumero(LocalDateTime fecha) {
        String prefijo = "#" + fecha.format(FORMATO_NUMERO) + "-";
        long delDia = ordenRepository.countByNumeroStartingWith(prefijo);
        return prefijo + String.format("%03d", delDia + 1);
    }

    private DatosCliente aDatosCliente(ClienteDTO c) {
        return new DatosCliente(c.nombre().trim(), c.apellidos().trim(), c.correo().trim().toLowerCase());
    }

    private Direccion aDireccion(DireccionDTO d) {
        return new Direccion(d.calle().trim(), vacioANull(d.departamento()), d.region(), d.comuna(),
                vacioANull(d.indicaciones()));
    }

    private String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}

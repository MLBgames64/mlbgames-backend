package cl.duoc.mlbgames.dto;

import cl.duoc.mlbgames.model.DatosCliente;
import cl.duoc.mlbgames.model.Direccion;
import cl.duoc.mlbgames.model.Orden;
import java.time.LocalDateTime;
import java.util.List;

// Lo que la API devuelve de una orden. El estado va en minúscula ("pagada" / "fallida").
public record OrdenDTO(Long id, String numero, LocalDateTime fecha, String estado, ClienteDTO cliente,
                       DireccionDTO direccion, List<ItemOrdenDTO> items, Integer total, String usuarioCorreo) {

    public static OrdenDTO desde(Orden orden) {
        DatosCliente c = orden.getCliente();
        Direccion d = orden.getDireccion();
        return new OrdenDTO(
                orden.getId(),
                orden.getNumero(),
                orden.getFecha(),
                orden.getEstado().name().toLowerCase(),
                new ClienteDTO(c.getNombre(), c.getApellidos(), c.getCorreo()),
                new DireccionDTO(d.getCalle(), d.getDepartamento(), d.getRegion(), d.getComuna(), d.getIndicaciones()),
                orden.getDetalles().stream().map(ItemOrdenDTO::desde).toList(),
                orden.getTotal(),
                orden.getUsuario().getCorreo());
    }
}

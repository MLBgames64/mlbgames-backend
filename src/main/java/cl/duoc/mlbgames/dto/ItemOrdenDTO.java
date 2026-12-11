package cl.duoc.mlbgames.dto;

import cl.duoc.mlbgames.model.DetalleOrden;

// Una línea de la boleta, con la misma forma que usa el frontend: { id, nombre, precio, cantidad }.
public record ItemOrdenDTO(Long id, String nombre, Integer precio, Integer cantidad) {

    public static ItemOrdenDTO desde(DetalleOrden detalle) {
        return new ItemOrdenDTO(
                detalle.getJuegoId(),
                detalle.getNombreJuego(),
                detalle.getPrecioUnitario(),
                detalle.getCantidad());
    }
}

package cl.duoc.mlbgames.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// @Embeddable: no es una tabla propia. Sus campos se guardan como columnas dentro de "ordenes".
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DatosCliente {

    @Column(name = "cliente_nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "cliente_apellidos", nullable = false, length = 80)
    private String apellidos;

    @Column(name = "cliente_correo", nullable = false, length = 100)
    private String correo;
}

package cl.duoc.mlbgames.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Dirección de entrega de una orden. También va embebida en la tabla "ordenes".
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Direccion {

    @Column(nullable = false, length = 120)
    private String calle;

    @Column(length = 20)
    private String departamento;

    @Column(nullable = false, length = 80)
    private String region;

    @Column(nullable = false, length = 80)
    private String comuna;

    @Column(length = 300)
    private String indicaciones;
}

package cl.duoc.mlbgames.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Entidad JPA: cada objeto Juego es una fila de la tabla "juegos" en SQLite.
// Lombok genera getters, setters, constructores y el builder.
@Entity
@Table(name = "juegos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Juego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotNull(message = "El precio es obligatorio.")
    @Positive(message = "El precio debe ser mayor que 0.")
    @Column(nullable = false)
    private Integer precio;

    // Opcional: si es null, el juego no está en oferta.
    @Positive(message = "El precio de oferta debe ser mayor que 0.")
    private Integer precioOferta;

    @NotBlank(message = "La imagen es obligatoria.")
    @Column(nullable = false)
    private String imagen;

    @NotBlank(message = "La categoría es obligatoria.")
    @Column(nullable = false, length = 50)
    private String categoria;

    @NotNull(message = "El stock es obligatorio.")
    @PositiveOrZero(message = "El stock no puede ser negativo.")
    @Column(nullable = false)
    private Integer stock;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres.")
    @Column(nullable = false, length = 1000)
    private String descripcion;
}

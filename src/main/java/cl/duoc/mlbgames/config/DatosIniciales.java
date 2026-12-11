package cl.duoc.mlbgames.config;

import cl.duoc.mlbgames.model.Juego;
import cl.duoc.mlbgames.model.Rol;
import cl.duoc.mlbgames.model.Usuario;
import cl.duoc.mlbgames.repository.JuegoRepository;
import cl.duoc.mlbgames.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Se ejecuta al levantar la API. Si la base de datos está vacía, carga los 6 juegos
// de la tienda y dos cuentas de prueba (un admin y un cliente).
@Slf4j
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final JuegoRepository juegoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (juegoRepository.count() == 0) {
            juegoRepository.saveAll(List.of(
                    juego("Grand Theft Auto IV", 19990, null, "/img/GTA_4.jpg", "Acción", 12,
                            "Acompaña a Niko Bellic en su historia por Liberty City."),
                    juego("Red Dead Redemption 2", 39990, 29990, "/img/RDR2.jpg", "Aventura", 8,
                            "Vive el ocaso del Viejo Oeste junto a Arthur Morgan y la banda de Van der Linde."),
                    juego("Elden Ring", 45000, null, "/img/EldenRing.jpg", "RPG", 3,
                            "RPG de acción en un enorme mundo abierto: las Tierras Intermedias."),
                    juego("God of War", 29990, null, "/img/GodOfWar.jpg", "Acción", 15,
                            "Kratos y su hijo Atreus se adentran en el mundo de la mitología nórdica."),
                    juego("The Last of Us Part II", 34990, 24990, "/img/TLOU2.jpg", "Aventura", 6,
                            "Una historia postapocalíptica protagonizada por Ellie."),
                    juego("Baldur's Gate 3", 49990, null, "/img/BG3.jpg", "RPG", 4,
                            "RPG por turnos basado en Dungeons & Dragons, con decisiones que cambian la historia.")));
            log.info("Se cargaron los juegos iniciales.");
        }

        crearUsuarioSiNoExiste("Administrador", "MLB Games", "admin@duocuc.cl", "Admin123!", Rol.ADMIN);
        crearUsuarioSiNoExiste("Cliente", "De Prueba", "cliente@duocuc.cl", "Cliente123!", Rol.CLIENTE);
    }

    private Juego juego(String nombre, int precio, Integer oferta, String imagen, String categoria, int stock,
                        String descripcion) {
        return Juego.builder()
                .nombre(nombre)
                .precio(precio)
                .precioOferta(oferta)
                .imagen(imagen)
                .categoria(categoria)
                .stock(stock)
                .descripcion(descripcion)
                .build();
    }

    private void crearUsuarioSiNoExiste(String nombre, String apellidos, String correo, String password, Rol rol) {
        if (usuarioRepository.existsByCorreo(correo)) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .nombre(nombre)
                .apellidos(apellidos)
                .correo(correo)
                .password(passwordEncoder.encode(password))
                .rol(rol)
                .fechaRegistro(LocalDateTime.now())
                .build());
        log.info("Usuario de prueba creado: {} ({})", correo, rol);
    }
}

package cl.duoc.mlbgames.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Configuración central de seguridad: qué rutas son públicas, cuáles piden sesión y cuáles piden rol ADMIN.
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFiltro jwtFiltro;

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                // API REST con token: no usamos cookies de sesión, así que CSRF no aplica.
                .csrf(AbstractHttpConfigurer::disable)
                // Usa la configuración CORS definida en config/CorsConfig
                .cors(Customizer.withDefaults())
                // STATELESS: el servidor no guarda sesiones; cada petición trae su token.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Preflight de CORS y página de error interna de Spring
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Autenticación: cualquiera puede registrarse e iniciar sesión
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()

                        // Juegos: ver es público; el stock crítico y crear/editar/eliminar son solo del ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/juegos/criticos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/juegos", "/api/juegos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/juegos", "/api/juegos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/juegos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/juegos/**").hasRole("ADMIN")

                        // Contacto: cualquiera envía un mensaje; solo el ADMIN los lee
                        .requestMatchers(HttpMethod.POST, "/api/contactos").permitAll()
                        .requestMatchers("/api/contactos", "/api/contactos/**").hasRole("ADMIN")

                        // Usuarios y listado completo de órdenes: solo ADMIN
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/ordenes").hasRole("ADMIN")

                        // Todo lo demás (comprar, mis órdenes, /api/auth/yo) pide sesión iniciada
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        // Sin token o con token inválido -> 401
                        .authenticationEntryPoint((request, response, ex) -> {
                            response.setStatus(401);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(
                                    "{\"estado\":401,\"mensaje\":\"Debes iniciar sesión para acceder a este recurso.\"}");
                        })
                        // Con token válido pero sin el rol necesario -> 403
                        .accessDeniedHandler((request, response, ex) -> {
                            response.setStatus(403);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(
                                    "{\"estado\":403,\"mensaje\":\"No tienes permisos para realizar esta acción.\"}");
                        }))
                // Nuestro filtro JWT corre antes del filtro de login por formulario de Spring.
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // BCrypt: transforma la contraseña en un hash irreversible (con "sal" aleatoria).
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

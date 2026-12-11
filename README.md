# MLB Games — Backend (Spring Boot)

API REST de la tienda **MLB Games** para **Desarrollo Fullstack II (DSY1104)** de Duoc UC — Examen Final Transversal.
El frontend en React está en el repositorio `fullstack-MLBGAMES`.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 17 + Spring Boot 3.5 | Base del proyecto (servidor Tomcat embebido en el puerto 8080). |
| Maven | Dependencias y compilación (`pom.xml`). |
| Spring Web | Controladores REST que reciben y responden JSON. |
| Spring Data JPA + Hibernate | Mapeo objeto-relacional: las clases `@Entity` se convierten en tablas. |
| SQLite | Base de datos en un archivo (`mlbgames.db`), con el dialecto `hibernate-community-dialects`. |
| Lombok | `@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`, `@Slf4j`: menos código repetitivo. |
| Spring Security + JWT (jjwt) | Login con token, contraseñas con BCrypt y permisos por rol (ADMIN / CLIENTE). |
| Bean Validation | Validaciones con anotaciones (`@NotBlank`, `@Positive`, `@Email`...). |

## Cómo ejecutarlo

**Requisitos:** JDK 17 o superior. Maven viene incluido en IntelliJ IDEA.

1. Abrir la carpeta en IntelliJ IDEA (*Open* → elegir la carpeta, que tiene el `pom.xml`) y esperar a que Maven descargue las dependencias.
2. Ejecutar la clase `MlbgamesBackendApplication`.
3. La API queda en `http://localhost:8080`. Al iniciar:
   - se crea el archivo **`mlbgames.db`** en la carpeta del proyecto, con las tablas generadas desde las entidades;
   - se cargan los 6 juegos iniciales y dos cuentas de prueba.

Desde la terminal también se puede ejecutar con `mvn spring-boot:run`, si tienen Maven instalado.

| Rol | Correo | Contraseña |
|---|---|---|
| Admin | `admin@duocuc.cl` | `Admin123!` |
| Cliente | `cliente@duocuc.cl` | `Cliente123!` |

Para ver los datos se abre `mlbgames.db` con **DB Browser for SQLite** o con la pestaña *Database* de IntelliJ (driver SQLite).

## Arquitectura por capas

```text
Petición HTTP (Axios desde React)
      │
      ▼
 JwtFiltro ──► SecurityConfig     (¿tiene token válido? ¿su rol puede entrar a esta ruta?)
      │
      ▼
 Controller   (@RestController)   recibe el JSON, valida con @Valid y responde con el código HTTP
      │
      ▼
 Service      (@Service)          reglas de negocio (stock, precio de oferta, número de orden...)
      │
      ▼
 Repository   (JpaRepository)     consultas a la base de datos sin escribir SQL
      │
      ▼
 SQLite       (mlbgames.db)
```

```text
src/main/java/cl/duoc/mlbgames/
├── MlbgamesBackendApplication.java
├── config/       CorsConfig (permite llamadas desde localhost:5173) y DatosIniciales (carga de datos)
├── controller/   JuegoController, AuthController, OrdenController, UsuarioController, ContactoController
├── dto/          Objetos de entrada/salida (records): LoginRequest, OrdenRequest, UsuarioDTO, OrdenDTO...
├── exception/    Excepciones propias + ManejadorGlobalExcepciones (@RestControllerAdvice)
├── model/        Entidades JPA: Juego, Usuario, Orden, DetalleOrden, MensajeContacto (+ @Embeddable)
├── repository/   Interfaces JpaRepository con consultas derivadas y JPQL
├── security/     SecurityConfig, JwtService, JwtFiltro, UsuarioDetallesService
└── service/      Lógica de negocio
```

## Modelo de datos

| Tabla | Entidad | Relación |
|---|---|---|
| `juegos` | `Juego` | — |
| `usuarios` | `Usuario` | Un usuario tiene muchas órdenes. |
| `ordenes` | `Orden` (+ `DatosCliente` y `Direccion` embebidos) | `@ManyToOne` con `Usuario` y `@OneToMany` con `DetalleOrden`. |
| `detalles_orden` | `DetalleOrden` | `@ManyToOne` con `Orden`. Guarda una copia del nombre y del precio al momento de comprar. |
| `mensajes_contacto` | `MensajeContacto` | — |

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/juegos` | Público | Lista de juegos |
| GET | `/api/juegos/{id}` | Público | Un juego (404 si no existe) |
| GET | `/api/juegos/ofertas` | Público | Juegos con precio de oferta |
| GET | `/api/juegos/categorias` | Público | Categorías sin repetir (JPQL) |
| GET | `/api/juegos/criticos?limite=5` | ADMIN | Juegos con poco stock |
| POST | `/api/juegos` | ADMIN | Crear (201) |
| PUT | `/api/juegos/{id}` | ADMIN | Actualizar |
| DELETE | `/api/juegos/{id}` | ADMIN | Eliminar (204) |
| POST | `/api/auth/registro` | Público | Crear cuenta de cliente (201, 409 si el correo existe) |
| POST | `/api/auth/login` | Público | Devuelve `{ token, usuario }` (401 si las credenciales fallan) |
| GET | `/api/auth/yo` | Con sesión | Usuario dueño del token |
| POST | `/api/ordenes` | Con sesión | Comprar: valida stock, toma los precios de la BD y descuenta stock |
| GET | `/api/ordenes/mias` | Con sesión | Compras del usuario |
| GET | `/api/ordenes` | ADMIN | Todas las órdenes |
| GET | `/api/usuarios` | ADMIN | Usuarios (sin contraseñas) |
| POST | `/api/contactos` | Público | Enviar mensaje de contacto |
| GET | `/api/contactos` | ADMIN | Ver mensajes |

### Respuestas de error

Todas tienen la misma forma (`ManejadorGlobalExcepciones`):

```json
{ "estado": 400, "mensaje": "Hay datos inválidos en la solicitud.", "errores": { "precio": "El precio debe ser mayor que 0." } }
```

| Código | Cuándo |
|---|---|
| 400 | Falla una validación o una regla de negocio (sin stock, oferta mayor que el precio). |
| 401 | Sin token, token vencido o alterado, o login incorrecto. |
| 403 | Token válido pero sin el rol necesario (un cliente intenta borrar un juego). |
| 404 | No existe el recurso. |
| 409 | Registro con un correo que ya existe. |

## Seguridad

- Las contraseñas se guardan con **BCrypt** (hash irreversible); nunca se devuelven en las respuestas.
- El login entrega un **JWT** firmado con la clave de `application.properties` (`jwt.secreto`), con el correo y el rol, válido por 8 horas.
- `JwtFiltro` lee `Authorization: Bearer <token>` en cada petición. Si la firma no calza (alguien modificó el token) o expiró, la petición queda como anónima.
- `SecurityConfig` define qué rutas son públicas, cuáles piden sesión y cuáles piden `ROLE_ADMIN`.
- `STATELESS`: el servidor no guarda sesiones; cada petición se valida por su token.

En `http/pruebas-api.http` hay peticiones listas para demostrar el 401 y el 403 desde IntelliJ (HTTP Client) o VS Code (REST Client).

## Equipo

Bastián Henríquez · Martín Valdés · Luis Romero — DSY1104, Duoc UC.

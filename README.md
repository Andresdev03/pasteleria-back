# Pastelería 1000 Sabores · Backend

API REST de la Pastelería 1000 Sabores (asignatura Desarrollo FullStack II, DSY1104).
**Spring Boot 4 + Spring Data JPA + MySQL 8.4**, con autenticación **JWT** (Spring Security) y documentación **Swagger**.

## Ejecutar con Docker (recomendado)

Requisito: Docker Desktop encendido.

```bash
docker compose up --build -d
```

Levanta MySQL y el backend en `http://localhost:8080`. En el primer arranque carga los 16 productos del caso (con stock) y los usuarios administrador y vendedor.

- Swagger: `http://localhost:8080/swagger-ui.html`
- Detener: `docker compose down` (los datos se conservan en el volumen `pasteleria_db_data`)
- Borrar la base y partir de cero: `docker compose down -v`

Sin Docker: Java 21 o superior y un MySQL 8 local; luego `mvnw.cmd spring-boot:run` (Windows). La conexión se cambia con las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`. Ver `GUIA_EJECUTAR_PROYECTO.md`.

## Usuarios de prueba

| Perfil | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@pasteleria.test` | `admin2026` |
| Vendedor | `vendedor@pasteleria.test` | `vendedor2026` |

Los clientes se crean con `POST /api/usuarios/registro`.

## Seguridad

- Las contraseñas se guardan cifradas con **BCrypt**.
- Login y registro devuelven un **token JWT** firmado (HMAC-SHA256) con el id, correo y rol del usuario; vence en 60 minutos (`jwt.expiracion-minutos`).
- El front envía el token en el header `Authorization: Bearer <token>`. `JwtFiltro` lo verifica en cada petición y `SecurityConfig` decide qué puede hacer cada rol.
- `POST /api/usuarios/renovar` entrega un token nuevo a partir de uno vigente.
- La clave de firma se configura con la variable `JWT_SECRET` (hay un valor por defecto solo para desarrollo).

## Endpoints

URL base: `http://localhost:8080/api`. Los errores salen como JSON: `{ "mensaje": "...", "errores": { "campo": "detalle" } }`.

| Método | Endpoint | Acceso | Descripción |
|---|---|---|---|
| GET | `/productos?categoria=&q=` | Público | Lista productos (con stock); filtra por categoría y nombre. |
| GET | `/productos/categorias` | Público | Lista las categorías. |
| GET | `/productos/{codigo}` | Público | Detalle de un producto. |
| POST | `/productos` | ADMIN | Crea un producto. `409` si el código existe. |
| PUT | `/productos/{codigo}` | ADMIN | Actualiza nombre, categoría, precio y **stock**. El vendedor recibe `403`. |
| DELETE | `/productos/{codigo}` | ADMIN | Elimina un producto. |
| POST | `/usuarios/registro` | Público | Registra un cliente y devuelve `{ token, usuario }`. |
| POST | `/usuarios/login` | Público | Devuelve `{ token, usuario }`. `401` si los datos son incorrectos. |
| POST | `/usuarios/renovar` | Con token | Devuelve un token nuevo. |
| POST | `/pedidos/cotizar` | Público | Calcula subtotal, descuento y total (con token aplica el descuento del usuario). |
| POST | `/pedidos` | Con token | Guarda el pedido y descuenta el stock. `409` si no hay stock suficiente. |
| GET | `/pedidos` | Con token | Cliente: sus pedidos. Administrador y vendedor: todos. |

## Reglas de negocio

- Descuentos (los aplica el servidor): 50 % para mayores de 50 años; 10 % con el código `FELICES50`. No se acumulan.
- El total de un pedido siempre lo calcula el servidor con los precios del catálogo.
- Cada compra descuenta el stock; no se puede comprar más de lo disponible.

## Tecnologías

Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Spring Security, JJWT 0.13, springdoc-openapi (Swagger), Bean Validation, MySQL 8.4, Maven y Docker Compose.

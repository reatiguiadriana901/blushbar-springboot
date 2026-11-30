# 💄 Blushbar API

API REST para la gestión de **Blushbar**, una tienda de maquillaje y skincare. Permite administrar el catálogo de categorías y productos, registrar usuarios y crear pedidos con cálculo automático de totales y descuento para clientes VIP.

Proyecto desarrollado con **Spring Boot** en Campuslands, aplicando lo visto en clase: arquitectura por capas, JPA, DTOs, validaciones, manejo de errores, documentación con Swagger y seguridad con JWT.

---

## 🛠️ Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4 | Framework principal |
| Spring Data JPA / Hibernate | Persistencia |
| MySQL | Base de datos |
| Spring Security + OAuth2 Resource Server | Autenticación con JWT y roles |
| Jakarta Validation | Validación de datos de entrada |
| springdoc-openapi (Swagger) | Documentación de la API |
| Lombok | Menos código repetitivo |
| Gradle | Gestión de dependencias |

---

## 📁 Estructura del proyecto

```
src/main/java/com/blushbar/blushbar
├── config/        → Seguridad (JWT y roles), CORS y Swagger
├── Controller/    → Endpoints REST
├── dto/           → Datos de entrada (Request) y salida (Response)
├── entity/        → Entidades JPA (tablas)
├── exception/     → Excepciones propias y manejo global de errores
├── repository/    → Acceso a la base de datos
└── service/       → Lógica de negocio
```

### Modelo de datos

| Entidad | Descripción | Relaciones |
|---|---|---|
| `Categoria` | Tipo de producto (labios, rostro…) | — |
| `Producto` | Nombre, marca, precio y stock | Pertenece a una `Categoria` |
| `Usuario` | Nombre, email, contraseña cifrada, rol y si es VIP | — |
| `Pedido` | Subtotal, descuento y total | Pertenece a un `Usuario`, tiene varios `DetallePedido` |
| `DetallePedido` | Producto, cantidad y precio del momento de la compra | Pertenece a un `Pedido` y a un `Producto` |

---

## ⚙️ Cómo ejecutarlo

### 1. Requisitos
- Java 21
- MySQL corriendo en el puerto `3307` con una base de datos llamada `blushbar`

### 2. Variables de entorno
Crea un archivo `.env` en la raíz del proyecto, tomando como base `.env.example`:

```properties
DB_PASSWORD=tu-clave-de-mysql
JWT_SECRET_BASE64=una-clave-en-base64-de-al-menos-32-bytes
TIME_EXPIRATION=3600
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

> El archivo `.env` está en el `.gitignore` y nunca debe subirse al repositorio.

### 3. Ejecutar

```bash
./gradlew bootRun
```

Las tablas se crean automáticamente al arrancar (`ddl-auto=update`).

### 4. Documentación
Con la app corriendo, abre:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI (JSON):** http://localhost:8080/v3/api-docs

---

## 🔐 Autenticación

La API usa **JWT** (*JSON Web Token*) y es **stateless**: el servidor no guarda sesiones.

1. **Registro** en `POST /api/auth/registro`. Todo usuario nuevo queda con rol `CLIENTE`.
2. **Login** en `POST /api/auth/login`. La respuesta trae un `accessToken`.
3. En cada petición protegida se envía el encabezado:
   ```
   Authorization: Bearer <accessToken>
   ```
   En Swagger se hace con el botón **Authorize 🔒**.

El token dura una hora como máximo y lleva el id del usuario y su rol.

### Crear un administrador
Los usuarios se registran como `CLIENTE`. Para dar permisos de administrador:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE email = 'correo@ejemplo.com';
```

Después hay que volver a hacer login para obtener un token con el nuevo rol.

---

## 🚪 Endpoints

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/auth/registro` | Registrar un usuario | Público |
| `POST` | `/api/auth/login` | Iniciar sesión y obtener el token | Público |
| `GET` | `/api/categorias` | Listar categorías | CLIENTE, ADMIN |
| `GET` | `/api/categorias/{id}` | Buscar una categoría | CLIENTE, ADMIN |
| `POST` | `/api/categorias` | Crear una categoría | ADMIN |
| `GET` | `/api/productos` | Listar productos | CLIENTE, ADMIN |
| `GET` | `/api/productos/{id}` | Buscar un producto | CLIENTE, ADMIN |
| `GET` | `/api/productos/categoria/{categoriaId}` | Productos de una categoría | CLIENTE, ADMIN |
| `GET` | `/api/productos/buscar?nombre=` | Buscar por nombre, ordenado por precio | CLIENTE, ADMIN |
| `POST` | `/api/productos` | Crear un producto | ADMIN |
| `POST` | `/api/pedidos` | Crear un pedido | CLIENTE, ADMIN |
| `GET` | `/api/pedidos/mios` | Ver mis pedidos | CLIENTE, ADMIN |
| `GET` | `/api/pedidos/{id}` | Ver un pedido (el cliente solo ve los suyos) | CLIENTE, ADMIN |
| `GET` | `/api/pedidos` | Listar todos los pedidos | ADMIN |

---

## 🧾 Ejemplo: crear un pedido

**Petición** `POST /api/pedidos`

```json
{
  "detalles": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

El cliente solo envía **qué productos quiere y cuántos**. El servidor:
- Identifica al usuario por el token.
- Toma los precios del catálogo, no del JSON.
- Rechaza productos repetidos o inexistentes.
- Aplica un **10 % de descuento** si el usuario es VIP.

**Respuesta** `201 Created`

```json
{
  "id": 1,
  "cliente": "Ana",
  "subtotal": 128000.00,
  "descuento": 12800.00,
  "total": 115200.00,
  "detalles": [
    {
      "id": 1,
      "productoId": 1,
      "productoNombre": "Labial rojo",
      "cantidad": 2,
      "precioUnitario": 45000.00,
      "importe": 90000.00
    },
    {
      "id": 2,
      "productoId": 3,
      "productoNombre": "Gloss nude",
      "cantidad": 1,
      "precioUnitario": 38000.00,
      "importe": 38000.00
    }
  ]
}
```

---

## ⚠️ Manejo de errores

Los errores se responden en formato **ProblemDetail** (estándar RFC 9457):

| Código | Cuándo |
|---|---|
| `400` | Datos inválidos o regla de negocio incumplida |
| `401` | Sin token, token vencido o credenciales incorrectas |
| `403` | El usuario no tiene el rol necesario |
| `404` | El recurso no existe |

---

## 👩‍💻 Autor

**Adriana Marcela Reatigui Mateus**
**Juliana Marcela Cañizares Marquez**

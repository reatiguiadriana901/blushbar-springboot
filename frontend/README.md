# 💄 Blushbar — Frontend

<p align="center">
  <b>Interfaz web de Blushbar</b>, tienda de maquillaje y skincare 🌸<br>
  Consume la <a href="../backend">API REST de Blushbar</a> construida con Spring Boot.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/estado-en%20construcción-ff69b4?style=for-the-badge" alt="Estado">
  <img src="https://img.shields.io/badge/API-Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/auth-JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT">
</p>

---

## 🌸 ¿Qué es?

Esta carpeta contendrá la parte *visual* de Blushbar: las pantallas con las que los clientes verán el catálogo y harán sus pedidos, y con las que el administrador gestionará la tienda.

El frontend *no se conecta a la base de datos*. Todo lo pide al backend por HTTP:


🖥️ Frontend (navegador)  ──fetch──▶️  ⚙️ Backend (Spring Boot :8080)  ──▶️  🗄️ MySQL


---

## 🗺️ Pantallas planeadas

| Pantalla | Para quién | Usa el endpoint |
|---|---|---|
| 🔐 Registro e inicio de sesión | Todos | POST /api/auth/registro · POST /api/auth/login |
| 🛍️ Catálogo de productos | Cliente | GET /api/productos · GET /api/categorias |
| 🔎 Buscador por nombre | Cliente | GET /api/productos/buscar?nombre= |
| 🛒 Carrito y confirmación de pedido | Cliente | POST /api/pedidos |
| 📦 Mis pedidos | Cliente | GET /api/pedidos/mios |
| ✨ Crear categorías y productos | Admin | POST /api/categorias · POST /api/productos |
| 📊 Todos los pedidos | Admin | GET /api/pedidos |

---

## 🔐 Conexión con el backend

1. El usuario inicia sesión y el backend responde con un *token JWT*.
2. El frontend guarda ese token y lo envía en cada petición:

js
fetch("http://localhost:8080/api/productos", {
  headers: { "Authorization": `Bearer ${token}` }
});


### 🌐 CORS
Como el frontend y el backend corren en *puertos distintos*, el backend debe autorizar el origen del frontend. Se configura en el .env del backend:

properties
CORS_ALLOWED_ORIGINS=http://localhost:5173


---

## 🚧 Estado

- [x] Backend con API REST, seguridad JWT y documentación en Swagger
- [ ] Diseño de pantallas
- [ ] Inicio de sesión y manejo del token
- [ ]

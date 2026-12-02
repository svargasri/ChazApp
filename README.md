# ChazApp 🌯

**Plataforma para gestionar pedidos de comida en las chazas de la Universidad Nacional de Colombia.**

Proyecto desarrollado para el curso **Ingeniería de Software I — Universidad Nacional de Colombia (UNAL)**.

ChazApp busca facilitar la consulta de menús y la gestión de pedidos en las chazas universitarias, permitiendo a los estudiantes realizar pedidos y a los vendedores administrarlos.

---

## 📌 Estado del proyecto

Actualmente, el repositorio contiene dos versiones:

- **Aplicación web:** versión principal construida con Spring Boot, Java, Thymeleaf, HTML, CSS y JavaScript.
- **Prototipo de escritorio:** versión anterior desarrollada en Java Swing, conservada en `oldFiles/` como referencia del desarrollo inicial.

---

## 🚀 Funcionalidades

La aplicación web permite:

- Consultar las chazas disponibles en el campus.
- Visualizar los menús y productos organizados por categorías.
- Consultar la disponibilidad en tiempo real y los precios de los productos.
- Realizar pedidos con cantidades específicas desde la interfaz web.
- Generar un PIN para identificar y reclamar los pedidos.
- Consultar y recibir notificaciones de cambios de estado de cada pedido desde "Mis pedidos" (CU-06).
- Gestionar la cola de pedidos desde el perfil del vendedor.
- Actualizar o rechazar pedidos y cambiar la disponibilidad de los productos.

---

## 📁 Estructura del proyecto

```text
ChazApp/
├── .devcontainer/                  # Configuración de GitHub Codespaces
│
├── oldFiles/                       # Prototipo anterior de escritorio
│
├── Spring/                         # Nueva aplicación web
│   ├── data/
│   │   └── chazapp.mv.db           # Base de datos H2
│   ├── doc-build/                  # Documentación técnica en HTML
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ChazApp/ChazApp/
│   │   │   │   ├── negocio/        # Servicios, DTOs y excepciones
│   │   │   │   ├── persistencia/   # Entidades, repositorios y carga inicial
│   │   │   │   └── presentacion/   # Controladores web y API REST
│   │   │   └── resources/
│   │   │       ├── db/             # Scripts SQL de datos iniciales
│   │   │       ├── static/         # CSS, JavaScript e imágenes
│   │   │       │   ├── css/        # Hojas de estilo (estilos.css)
│   │   │       │   ├── img/        # Logos, banners y fotos de productos
│   │   │       │   └── js/         # Lógica del cliente (app.js)
│   │   │       ├── templates/      # Plantillas HTML con Thymeleaf
│   │   │       │   ├── app.html
│   │   │       │   └── fragmentos.html
│   │   │       └── application.properties
│   │   └── test/                   # Pruebas automatizadas
│   ├── pom.xml                     # Dependencias y configuración Maven
│   ├── mvnw                        # Maven Wrapper para Linux / macOS
│   └── mvnw.cmd                    # Maven Wrapper para Windows
│
├── ChazApp-Documentacion.pdf       # Documentación del proyecto
├── .gitignore
└── README.md
```

---

## 🛠️ Tecnologías

### Aplicación web (Spring Boot)

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot | Framework principal |
| Maven | Gestión de dependencias y construcción |
| Spring MVC | Manejo de solicitudes web y endpoints REST |
| Thymeleaf | Renderizado de vistas HTML |
| HTML5 / CSS3 | Estructura y estilos de la interfaz web |
| JavaScript | Interactividad en el cliente y consumo de la API |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | Mapeo objeto-relacional |
| H2 | Base de datos durante el desarrollo |

---

## 💻 Requisitos

Para ejecutar la aplicación web:

- Java JDK 21 o superior.
- Git (para clonar el repositorio).

---

## ▶️ Cómo ejecutar la aplicación web

La versión actual se encuentra dentro de la carpeta `Spring/`.

### Windows 🪟

```powershell
# 1. Clonar el repositorio
git clone https://github.com/Danmunozbe/ChazApp.git

# 2. Entrar al proyecto Spring
cd ChazApp\Spring

# 3. Ejecutar la aplicación
.\mvnw.cmd spring-boot:run
```

### Linux / macOS 🐧🍎

```bash
# 1. Clonar el repositorio
git clone https://github.com/Danmunozbe/ChazApp.git

# 2. Entrar al proyecto Spring
cd ChazApp/Spring

# 3. Dar permisos de ejecución al Maven Wrapper
chmod +x mvnw

# 4. Ejecutar la aplicación
./mvnw spring-boot:run
```

Una vez iniciada, acceder desde el navegador a:

**http://localhost:8080/**

### Consola de base de datos H2

Durante el desarrollo se utiliza H2 como base de datos, precargada con datos iniciales desde `Spring/src/main/resources/db/datos-iniciales.sql`.

La consola está disponible en:

**http://localhost:8080/h2-console**

Los datos de conexión se encuentran en `Spring/src/main/resources/application.properties` y los archivos de datos en `Spring/data`.

---

## 👥 Equipo de desarrollo

| Usuario | Responsabilidad |
|---|---|
| Danmunozbe | Backend / Base de datos |
| santiagomoralesmanrique | Frontend |
| diego251307 | Frontend |
| LeonardoDelgado1905 | Base de datos |

---

**Ingeniería de Software I — Universidad Nacional de Colombia**
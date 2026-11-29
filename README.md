# Productos de aseguradoras · microservicio reactivo con Java 17

[![CI](https://github.com/joss30sg/Crud-con-Java-17-Productos/actions/workflows/ci.yml/badge.svg)](https://github.com/joss30sg/Crud-con-Java-17-Productos/actions/workflows/ci.yml)
[![Imagen Docker](https://github.com/joss30sg/Crud-con-Java-17-Productos/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/joss30sg/Crud-con-Java-17-Productos/pkgs/container/crud-con-java-17-productos)

CRUD reactivo del catálogo de productos de seguros (vida, salud, vehicular, hogar, viajes y accidentes),
hecho con Java 17, Spring Boot 3.5, WebFlux, Spring Data R2DBC y H2.

```
.
├── backend/              microservicio product-service (código, 165 tests, Postman, README)
├── docker-compose.yml    levanta todo con un comando
├── .devcontainer/        para abrirlo en GitHub Codespaces
└── .github/workflows/    CI (Windows, Linux, macOS y Docker) y publicación de la imagen
```

## Cómo ejecutarlo

Con Docker (no hace falta Java):

```bash
docker compose up -d --build
docker compose logs product-service   # usuario y contraseña generados en el primer arranque
```

Abre http://localhost:8080 y se carga Swagger UI.

Con la imagen ya publicada:

```bash
docker run -d -p 8080:8080 -v product-secrets:/app/secrets ghcr.io/joss30sg/crud-con-java-17-productos:1.0.0
```

Sin Docker (Java 17+):

```bash
cd backend
./mvnw verify            # compila, ejecuta los tests y valida la cobertura
./mvnw spring-boot:run   # necesita APP_JWT_SECRET, APP_ADMIN_PASSWORD y APP_VIEWER_PASSWORD
```

## Documentación

Todo el detalle está en [backend/README.md](backend/README.md):

- [Compilar y ejecutar con Docker](backend/README.md#2-compilar-y-ejecutar-con-docker)
- [Tests y reporte de cobertura (JaCoCo)](backend/README.md#4-tests-y-reporte-de-cobertura)
- [Endpoints](backend/README.md#5-endpoints) y [ejemplos con cURL y Postman](backend/README.md#6-ejemplos-de-consumo-curl-y-postman)
- [Arquitectura](backend/README.md#7-arquitectura-y-decisiones) y [dónde está cada requisito](backend/README.md#8-dónde-está-cada-requisito)

## Ramas

Trunk-Based Development con Conventional Commits: el trabajo se hace en `feature`, se integra a `master`
solo con el CI en verde, y `release/1.0.0` (tag `v1.0.0`) marca la versión entregada. Cada rama publica su
imagen en GitHub Container Registry (`:master`, `:feature`, `:1.0.0`).

# product-service

Microservicio reactivo para el catálogo de productos de seguros (vida, salud, vehicular, hogar, viajes y
accidentes). CRUD con `Mono`/`Flux` sobre Spring WebFlux y persistencia no bloqueante con R2DBC + H2.

Stack: Java 17 · Spring Boot 3.5 · WebFlux · Spring Data R2DBC · H2 (driver R2DBC) · JUnit 5 · Mockito ·
JaCoCo · Docker / Docker Compose. Como extra, la API está protegida con JWT (roles `ADMIN` y `USER`).

## Contenido

1. [Inicio rápido](#1-inicio-rápido)
2. [Compilar y ejecutar con Docker](#2-compilar-y-ejecutar-con-docker)
3. [Ejecutar sin Docker](#3-ejecutar-sin-docker)
4. [Tests y reporte de cobertura](#4-tests-y-reporte-de-cobertura)
5. [Endpoints](#5-endpoints)
6. [Ejemplos de consumo (cURL y Postman)](#6-ejemplos-de-consumo-curl-y-postman)
7. [Arquitectura y decisiones](#7-arquitectura-y-decisiones)
8. [Dónde está cada requisito](#8-dónde-está-cada-requisito)

## 1. Inicio rápido

```bash
docker compose up -d --build        # desde la raíz del repositorio
docker compose logs product-service # usuario y contraseña generados en el primer arranque
```

Luego abre http://localhost:8080 (redirige a Swagger UI).

## 2. Compilar y ejecutar con Docker

No hace falta tener Java ni Maven: la imagen se compila dentro de Docker (multi-etapa, con los tests) y la
imagen final usa `eclipse-temurin:17-jre-alpine` con un usuario sin privilegios.

```bash
# Desde la raíz del repositorio: construye la imagen y levanta el servicio
docker compose up -d --build

docker compose ps                   # STATUS debe pasar a "healthy"
docker compose logs product-service # credenciales del primer arranque
docker compose down                 # detener (los datos quedan en el volumen)
docker compose down -v              # detener y borrar datos y credenciales
```

**Credenciales.** El repositorio no guarda ninguna contraseña. Si no defines las variables, el contenedor
genera valores aleatorios la primera vez, los guarda en el volumen `product-secrets` y los muestra en el log.
Para usar las tuyas, crea un `.env` junto al `docker-compose.yml` (está en `.gitignore`) o pásalo con
`--env-file`:

```properties
APP_JWT_SECRET=<mínimo 32 caracteres>
APP_ADMIN_USER=admin
APP_ADMIN_PASSWORD=<contraseña>
APP_VIEWER_USER=consulta
APP_VIEWER_PASSWORD=<contraseña>
DB_USERNAME=product_user
DB_PASSWORD=<contraseña>
```

Otras opciones: `SKIP_TESTS=true` para construir más rápido, `APP_PORT=9090` para otro puerto y
`APP_DOCS_ENABLED=false` para ocultar Swagger. Sin Compose:
`docker build -t product-service:1.0.0 backend`.

## 3. Ejecutar sin Docker

Requiere Java 17 o superior (Maven viene con el wrapper).

```bash
export APP_JWT_SECRET="$(openssl rand -hex 32)"
export APP_ADMIN_PASSWORD="<contraseña>" APP_VIEWER_PASSWORD="<contraseña>"
cd backend
./mvnw spring-boot:run              # Windows: .\mvnw.cmd spring-boot:run
```

Sin `APP_JWT_SECRET` y las contraseñas la aplicación no arranca, a propósito.

## 4. Tests y reporte de cobertura

```bash
cd backend
./mvnw test     # 165 tests + reporte JaCoCo
./mvnw verify   # además exige 70 % de cobertura en la capa de servicios (si no, falla el build)
```

Los tests no necesitan variables de entorno. El reporte queda en `backend/target/site/jacoco/`:

- `index.html`: cobertura por paquete y clase.
- `cumplimiento-cobertura.html`: el mínimo exigido (70 %) frente a la cobertura real de los servicios.

Resultado actual: 100 % de líneas, instrucciones y ramas en `application.usecase`. El umbral está en la
propiedad `jacoco.service.minimum` del `pom.xml`.

| Qué se prueba | Cómo |
|---|---|
| Servicios (lógica de negocio) | JUnit 5 + Mockito + `StepVerifier`, 6 clases |
| Controladores | `WebTestClient`: códigos HTTP, JSON, validaciones y errores |
| Persistencia | Repositorio contra H2 real (orden, `UNIQUE`, `CHECK`, versión) |
| Integración | Aplicación completa con seguridad y base de datos |
| Arquitectura | `CleanArchitectureTest`: dominio y aplicación no dependen de Spring |

## 5. Endpoints

| Método | Ruta | Rol | Respuesta |
|---|---|---|---|
| `POST` | `/api/v1/auth/token` | público | `200` con el token JWT |
| `POST` | `/api/v1/insurance-products` | ADMIN | `201` + `Location` + `ETag` |
| `GET` | `/api/v1/insurance-products?page=0&size=20` | USER, ADMIN | `200` página (`Mono`) |
| `GET` | `/api/v1/insurance-products/all` | USER, ADMIN | `200` catálogo completo (`Flux`, JSON o NDJSON) |
| `GET` | `/api/v1/insurance-products/{id}` | USER, ADMIN | `200` + `ETag` |
| `PUT` | `/api/v1/insurance-products/{id}` | ADMIN | `200`; exige la cabecera `If-Match` con la versión |
| `DELETE` | `/api/v1/insurance-products/{id}` | ADMIN | `204` |

Cuerpo de `POST` y `PUT`:

```json
{
  "code": "VID-TERM-01",
  "name": "Seguro de Vida Temporal",
  "insurer": "Aseguradora Andina",
  "type": "VIDA",
  "description": "Cobertura por fallecimiento e invalidez",
  "monthlyPremium": 45.90,
  "coverageAmount": 100000.00
}
```

`code` es único (3 a 30 caracteres), `type` es uno de `VIDA`, `SALUD`, `VEHICULAR`, `HOGAR`, `VIAJES` o
`ACCIDENTES`, y la cobertura debe ser mayor que la prima.

Los errores usan el formato RFC 9457 (`application/problem+json`): `400` datos inválidos, `401` sin token,
`403` rol sin permiso, `404` no existe, `409` código repetido, `412` versión desactualizada y `428` falta
`If-Match`.

## 6. Ejemplos de consumo (cURL y Postman)

### cURL

```bash
BASE=http://localhost:8080

# Login: devuelve el token
TOKEN=$(curl -s -X POST $BASE/api/v1/auth/token -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"$APP_ADMIN_PASSWORD\"}" | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')

# Crear
curl -i -X POST $BASE/api/v1/insurance-products \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"code":"VID-TERM-01","name":"Seguro de Vida Temporal","insurer":"Aseguradora Andina","type":"VIDA","monthlyPremium":45.90,"coverageAmount":100000}'
# HTTP/1.1 201 Created · Location: /api/v1/insurance-products/1 · ETag: "0"

# Listar (paginado) y listar todo como flujo
curl "$BASE/api/v1/insurance-products?page=0&size=10" -H "Authorization: Bearer $TOKEN"
curl "$BASE/api/v1/insurance-products/all" -H "Authorization: Bearer $TOKEN" -H "Accept: application/x-ndjson"

# Consultar
curl -i $BASE/api/v1/insurance-products/1 -H "Authorization: Bearer $TOKEN"

# Actualizar con la versión leída (si otro la cambió antes, responde 412)
curl -i -X PUT $BASE/api/v1/insurance-products/1 \
  -H "Authorization: Bearer $TOKEN" -H 'If-Match: "0"' -H "Content-Type: application/json" \
  -d '{"code":"VID-TERM-01","name":"Vida Temporal Plus","insurer":"Aseguradora Andina","type":"VIDA","monthlyPremium":55.00,"coverageAmount":150000}'

# Eliminar
curl -i -X DELETE $BASE/api/v1/insurance-products/1 -H "Authorization: Bearer $TOKEN"
# HTTP/1.1 204 No Content
```

En Windows PowerShell usa `curl.exe` o Git Bash.

### Postman

En `docs/postman/` están la colección (20 peticiones con pruebas automáticas) y los entornos `local` y
`codespaces`. Importa la colección y un entorno, completa `adminPassword` y `viewerPassword`, y ejecuta
**Run collection**. Cubre el CRUD completo y los errores 400, 401, 403, 404, 409, 412 y 428.

### Swagger UI

En http://localhost:8080 pulsa **Authorize**, escribe usuario y contraseña, y luego **Execute** en cualquier
endpoint: Swagger obtiene y envía el token solo. Pegar la URL de la API en el navegador da `401`, porque así
no se envía el token.

## 7. Arquitectura y decisiones

Arquitectura hexagonal en tres capas; las dependencias apuntan hacia el dominio:

```
domain          modelo Product (record), reglas, excepciones, puerto ProductRepositoryPort
application     un caso de uso por operación (crear, listar, listar todo, consultar, actualizar, eliminar)
infrastructure  controladores WebFlux, adaptador R2DBC, seguridad JWT, Swagger y manejo de errores
```

- **Reactivo de punta a punta:** `Mono`/`Flux` desde el controlador hasta R2DBC, sin `.block()`.
- **Errores:** un `@RestControllerAdvice` traduce las excepciones a RFC 9457 con el código HTTP correcto.
- **Persistencia:** `schema.sql` se ejecuta al iniciar con `ConnectionFactoryInitializer`; la tabla tiene
  `UNIQUE(code)`, `CHECK(coverage_amount > monthly_premium)` y una columna `version`.
- **Concurrencia optimista:** el `PUT` exige `If-Match` con la versión; si cambió, responde `412`.
- **SOLID:** casos de uso pequeños con una sola responsabilidad, dependencias hacia interfaces (puertos) y
  ensamblado en `BeanConfiguration`.

Decisiones que cambiaría en producción: PostgreSQL en lugar de H2, Flyway para las migraciones, un proveedor
de identidad (Keycloak, Azure AD) en lugar del login propio, y rate limiting en un API Gateway.

## 8. Dónde está cada requisito

Rutas dentro de `backend/src/main/java/com/microservice/product/` salvo que se indique otra.

| Requisito | Dónde |
|---|---|
| Java 17, Spring Boot 3.x, dependencias | `backend/pom.xml` |
| Records | `domain/model/Product.java`, `infrastructure/web/dto/` |
| CRUD con `Mono` y `Flux` | `infrastructure/web/controller/ProductController.java` |
| Manejo de errores | `infrastructure/web/error/GlobalExceptionHandler.java`, `ErrorResponseFactory.java` |
| Lambdas, Streams, Optional | `application/usecase/`, `domain/model/Product.java`, `ErrorResponseFactory.java` |
| Configuración R2DBC | `infrastructure/config/R2dbcConfiguration.java`, `src/main/resources/application.yml` |
| `schema.sql` | `src/main/resources/schema.sql` |
| Tests de servicios (Mockito) | `src/test/java/.../application/usecase/` |
| Tests de controladores (WebTestClient) | `ProductControllerTest.java`, `AuthControllerTest.java`, `ProductCrudIntegrationTest.java` |
| JaCoCo ≥ 70 % | `jacoco-maven-plugin` en `backend/pom.xml` |
| Dockerfile | `backend/Dockerfile`, `backend/docker/entrypoint.sh` |
| Docker Compose | `docker-compose.yml` (raíz) |
| Arquitectura limpia | `src/test/java/.../architecture/CleanArchitectureTest.java` |

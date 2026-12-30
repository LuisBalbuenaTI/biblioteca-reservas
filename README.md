# Evaluación final - Sistema de reserva de libros (Biblioteca)

Aplicación full stack para gestionar la reserva de libros de una biblioteca.
Curso **Java AI Full Stack Developer (MitoCode, 2026-IV)**. El proyecto sigue la misma estructura y convenciones que **MediApp** (el proyecto del curso).

- **Backend:** Spring Boot 4.1 (Java 25, Maven), Spring Data JPA, Bean Validation, ModelMapper, Spring HATEOAS. REST/JSON.
- **Frontend:** Angular 22 (Signals, signal forms, `httpResource`, stores) + Angular Material + Chart.js.
- **Base de datos:** PostgreSQL local (Docker) o perfil `h2` en memoria para probar sin instalar nada.
- **Trabajo con IA:** specs por funcionalidad en [`.agents/features/`](.agents/features), subagente en [`.agents/subagents/`](.agents/subagents) y skills en cada proyecto, como en el curso.

## Alcance
- CRUD de **categorías**, **libros** y **clientes**.
- **Registrar una reserva** con uno o más libros (`reservation` + `reservation_detail`) mediante un wizard.
- **Listar todas las reservas** con fecha, cliente y libros.
- **Buscar reservas** por DNI/nombre del cliente o por rango de fechas, y ver su detalle.
- **Reporte** (gráfico) de reservas por fecha.
- Validaciones de entrada (mensajes en `messages*.properties`) y manejo centralizado de excepciones.
- Sin préstamos, devoluciones, multas ni pagos. Spring Security no se implementa (es opcional).

## Estructura
```
.agents/features/      specs: category-crud, client-crud, book-crud, reservation-wizard, reservation-search, report-query
.agents/subagents/     writer-full-stack-code
library-backend/       com.mitocode: model, dto, repo, service(+impl), controller, config, exception, util
library-frontend/      src/app: model, services, store, pages (+forms), shared, interceptor
docker-compose.yml     PostgreSQL local
```

## Modelo de datos
`category` 1─N `book` · `client` 1─N `reservation` 1─N `reservation_detail` N─1 `book`

## Cómo ejecutarlo

### 1) Backend (puerto 8080)

**Opción rápida, sin base de datos instalada (H2 en memoria, con datos de ejemplo):**
```bash
cd library-backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

**Con PostgreSQL (Docker):**
```bash
docker compose up -d
cd library-backend
./mvnw spring-boot:run
```
Las credenciales se leen de variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`); los valores por defecto coinciden con `docker-compose.yml`. **No se suben credenciales al repositorio.** Para Supabase, define `DB_URL` (`jdbc:postgresql://<host>:5432/postgres`), `DB_USERNAME` y `DB_PASSWORD` en tu entorno.

Con una base vacía se cargan categorías, libros y clientes de ejemplo (`DataLoader`).

Pruebas de integración (H2): `./mvnw test`

### 2) Frontend (puerto 4200)
```bash
cd library-frontend
npm install
npm start
```
Abre http://localhost:4200 (el backend debe estar en http://localhost:8080; se cambia en `src/environments/`).

## Pantallas
| Menú | Qué hace |
|---|---|
| Reservas | Lista todas las reservas; ver detalle y eliminar (pantalla inicial) |
| Buscar | Busca reservas (pestañas *Datos del cliente* / *Fechas*) y abre el detalle |
| Registrar reserva | Wizard: cliente, fecha y libros → revisar → guardar |
| Categorías | CRUD con formulario en rutas hijas |
| Libros | CRUD con formulario en `MatDialog` y selector de categoría |
| Clientes | CRUD con paginación en servidor |
| Reporte | Gráfico de reservas por fecha (líneas, barras, dona, radar, torta) |

## Endpoints principales
| Recurso | Ruta |
|---|---|
| Categorías, libros, clientes | `/v1/categories`, `/v1/books`, `/v1/clients` (GET, GET/{id}, POST, PUT/{id}, DELETE/{id}, `GET /pageable`, `GET /hateoas/{id}`) |
| Reservas | `/v1/reservations` (GET, GET/{id}, POST, PUT/{id}, DELETE/{id}) |
| Buscar por datos del cliente | `POST /v1/reservations/search/others` con `{ "dni": "...", "fullname": "..." }` (nombre en minúsculas) |
| Buscar por fechas | `GET /v1/reservations/search/dates?date1=2026-12-01T00:00:00&date2=2026-12-31T23:59:59` |
| Reporte | `GET /v1/reservations/countByDate` |
| Idioma de mensajes | `GET /v1/languages/change/{es|en|fr}` |

Ejemplo:
```bash
curl -X POST localhost:8080/v1/reservations -H "Content-Type: application/json" \
  -d '{"client":{"idClient":1},"reservationDate":"2026-12-01T00:00:00","details":[{"book":{"idBook":1}},{"book":{"idBook":3}}]}'
```

## Errores
Formato: `{ "datetime": "...", "message": "...", "details": "uri=/v1/..." }` con `400` (validación, fecha inválida, libro repetido o no disponible), `404` (no existe), `409` (ISBN/DNI duplicado o registro en uso) y `500`.

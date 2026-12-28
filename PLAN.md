# PLAN — Trabajo Final Java AI Full Stack (MITOCODE)

**Tarea:** Sistema de Reserva de Libros para una Biblioteca
**Fuente:** `tarea.pdf` (3 páginas)
**Fecha máxima de presentación:** 31 de diciembre de 2026
**Directorio del proyecto:** `D:\PRJs\TAREA_IA`
**Fecha de elaboración del plan:** 28 de diciembre de 2026

---

## 1. Resumen de la tarea

Desarrollar una aplicación Full Stack de reserva de libros:

- **Backend:** Spring Boot 4.x (REST + JSON)
- **Frontend:** Angular 22
- **Base de datos:** PostgreSQL (Supabase)
- **Extras obligatorios:** Specs y Agentes de IA incluidos en el repositorio
- **Entrega:** repositorio(s) público(s) con README y `.gitignore` limpio → enlace a `cursos@mitocodenetwork.com`

### Alcance (según consigna)

- CRUD de Categoría, Libro y Cliente.
- Registro de una Reserva con uno o más libros (vía `DetalleReserva`).
- Listado de reservas (fecha, cliente, libros) y consulta de reservas por cliente.
- Validación de requests con `@Valid` + control global de excepciones.
- **No se requiere:** préstamos, devoluciones, multas, pagos, inventario avanzado ni notificaciones.
- Spring Security es opcional (no se implementará).

### Entidades mínimas

| Entidad | Campos |
|---|---|
| Categoría | id, nombre, descripción, estado |
| Libro | id, título, autor, isbn, disponible, categoría |
| Cliente | id, nombres, apellidos, cédula, email |
| Reserva | id, fechaReserva, cliente, detalleReserva |
| DetalleReserva | id, reserva, libro |

**Relaciones:** Libro → Categoría (ManyToOne); Reserva → Cliente (ManyToOne); Reserva 1..* DetalleReserva; DetalleReserva → Libro (ManyToOne).

---

## 2. Entorno verificado

| Tool | Estado | Versión |
|---|---|---|
| JDK | ✅ | 17.0.2 |
| Maven | ✅ | 3.6.3 (verificar compatibilidad con SB 4 → usar wrapper `mvnw` si falla) |
| Node / npm | ✅ | 22.18.0 / 11.16.0 |
| Angular CLI | ✅ | instalado |
| Docker | ✅ | 28.3.2 |
| Git | ✅ | 2.50.1 |
| psql local | ❌ | no instalado → se usa Supabase (elegido) |

### Versiones objetivo (verificadas en Maven Central / npm)

| Requisito | Versión a usar |
|---|---|
| Spring Boot 4.x | **4.2.1** (última estable; también existe 4.1.4) |
| Angular | **22.3.4** (`@angular/core` latest) |
| Node | 22.x (requerido por Angular 22) |

---

## 3. Decisiones tomadas

1. **Base de datos:** Supabase para la entrega; para desarrollo e integración local se usó PostgreSQL 17 en Docker (mismo driver/SQL).
   - Connection string como **variable de entorno local**; nunca commiteado.
2. **Repositorio:** monorepo único (`backend/`, `frontend/`, `docs/`).
3. **Specs y Agentes:** en `docs/specs/` y `docs/agents/`, commiteados **antes** de implementar (la consigna exige que la Spec se cree antes de implementar la funcionalidad).

---

## 4. Estructura final del repositorio

```
TAREA_IA/
├── .gitignore                          # target/, node_modules/, .env, *.secret.yml, IDE
├── README.md                           # requisitos + pasos DB, backend, frontend
├── PLAN.md                             # este archivo
├── docs/
│   ├── specs/
│   │   └── spec-reserva.md             # Spec "Registro de Reserva" (previa a implementar)
│   └── agents/
│       └── backend-reviewer-agent.md   # Agente IA de revisión backend
├── backend/                            # Spring Boot 4.2.x (Maven)
│   ├── pom.xml  (o mvnw + mvnw.cmd)
│   └── src/
│       ├── main/java/...               # entities, dtos, repositories, services, controllers, exceptions
│       ├── main/resources/application.yml   # DB por variables de entorno
│       └── test/java/...               # tests MockMvc / integración
└── frontend/                           # Angular 22.3.x
    └── src/app/
        ├── core/                       # modelos, servicios HttpClient, interceptor
        └── features/
            ├── libros/
            ├── clientes/
            ├── categorias/
            └── reservas/               # nueva + listado
```

---

## 5. Fases de trabajo

### Fase 0 — Andamiaje ✅ (28/12/2026)
- [x] `git init` + `.gitignore` completo (sin secretos, `target/`, `node_modules/`, IDE).
- [x] `backend/` con Spring Initializr: web, validation, data-jpa, postgresql → parent `4.2.1`.
- [x] `frontend/` con `ng new --routing --style=css` (Angular 22.3.4, zoneless + vitest).
- [x] Commits iniciales.

### Fase 1 — Specs y Agentes (ANTES del código funcional) ✅ (28/12/2026)
- [x] `docs/specs/spec-reserva.md`:
  - objetivo, actores, flujo (elegir cliente → seleccionar ≥1 libro disponible → confirmar)
  - modelo de datos y endpoints (`POST /api/reservas`, `GET /api/reservas`, `GET /api/reservas/cliente/{id}`)
  - validaciones (`@NotNull`, ≥1 detalle, libro disponible), errores (400/404/409), criterios de aceptación
- [x] `docs/agents/backend-reviewer-agent.md`:
  - rol (revisor backend Spring Boot), convenciones (capas controller→service→repository, DTOs, sin lógica en controllers)
  - checklist: validación, excepciones, transacciones en reserva, sin secretos, API REST correcta
- [x] Commit de specs (commit `d2aa6d8`, previo a todo el código funcional).

### Fase 2 — Backend Spring Boot 4.2 ✅ (28/12/2026)
- [x] Entidades JPA con relaciones (5 entidades de la tabla §1).
- [x] DTOs de entrada/salida + mapper manual simple (sin MapStruct).
- [x] Services con `@Transactional`:
  - CRUD Libro / Cliente / Categoría
  - `registrarReserva(dto)`: valida cliente, ≥1 detalle, libros existentes y disponibles; crea Reserva + detalles en una transacción
  - `listarReservas()` (fecha, cliente, libros) y `reservasPorCliente(id)`
- [x] Controllers REST bajo `/api/...` con `@Valid`.
- [x] `GlobalExceptionHandler` (`@RestControllerAdvice`): 400 (validación + JSON malformado), 404 (`ResourceNotFound` + rutas inexistentes), 409 (regla de negocio + duplicados FK), 500.
- [x] `application.properties` con `${DB_URL}`, `${DB_USER}`, `${DB_PASSWORD}` — sin valores reales en git. CORS para `http://localhost:4200`.
- [x] Tests: **13/13 en verde** (contrato HTTP de reserva, validación anidada, servicio con mocks, contexto).
- [x] **Revisión con el Agente IA** (`docs/agents/backend-reviewer-agent.md`): ⚠️ aprobado con 4 hallazgos → corregidos (`@Valid` en cascada ×3, bloqueo pesimista anti-carrera).

### Fase 3 — Base de datos ✅ (28/12/2026 — parcial: Docker local)
- [x] Para integración local: PostgreSQL 17 en Docker (`biblioteca-pg`), variables `DB_URL/DB_USER/DB_PASSWORD` en el entorno (no en git).
- [x] `docs/schema.sql` (o `ddl-auto: update`) + seed de ejemplo (opcional).
- [x] README: cómo configurar la DB (Supabase y local).
- [x] **Pendiente entrega:** crear proyecto Supabase y usar su connection string (variables locales).
- [x] **Hecho (28/12/2026):** proyecto Supabase `biblioteca` (us-west-2) conectado vía transaction pooler IPv4 (`prepareThreshold=0`, usuario `postgres.<ref>`) — E2E completo en la nube: **22/22 PASS**.

### Fase 4 — Frontend Angular 22.3 ✅ (28/12/2026)
- [x] `core/`: modelos TS, servicios `HttpClient` por entidad, manejo de errores en `api.service.ts`.
- [x] Pantallas:
  - **Libros:** tabla + crear/editar/eliminar (selector de categoría, flag disponible)
  - **Clientes:** CRUD (nombres, apellidos, cédula, email)
  - **Categorías:** CRUD (nombre, descripción, estado)
  - **Nueva Reserva:** selector de cliente + checklist de libros disponibles
  - **Listado de Reservas:** fecha, cliente, libros reservados (+ filtro por cliente)
- [x] Routing + menú; estilos CSS puros (sin librerías externas).
- [x] Build de producción OK (329 kB) y tests **2/2 en verde** (vitest).

### Fase 5 — Integración y verificación ✅ (28/12/2026)
- [x] End-to-end por API: categoría → 2 libros → cliente → reserva de 2 libros → listado → reservas por cliente → **27+ checks PASS** (incluye 400/404/409, cascada `@Valid`, JSON malformado, cédula duplicada, DELETE protegido por FK → 409).
- [x] Corregidos: CORS, validaciones anidadas, manejo de errores (409/400/404), carrera de disponibilidad.

### Fase 6 — Entrega
- [x] `README.md`: requisitos (JDK 17, Maven wrapper, Node 22+), setup DB, `mvnw spring-boot:run`, `ng serve`, estructura, specs/agentes.
- [ ] Smoke test de la UI en navegador (`ng serve` + flujo completo por pantalla).
- [x] Cambio a Supabase (variables locales con connection string real) — E2E 22/22 PASS en la nube.
- [x] Revisión final de `.gitignore` + búsqueda de secretos antes de cada commit.
- [x] Repo **público** (GitHub): https://github.com/natafmc/Final_Curso_Java_AI_Full_Stack — el envío del enlace a `cursos@mitocodenetwork.com` lo realiza el estudiante (prohibido enviar desde el asistente).

---

## 6. API REST planificada

| Método | Ruta | Descripción |
|---|---|---|
| GET/POST/PUT/DELETE | `/api/categorias` (+`/{id}`) | CRUD Categoría |
| GET/POST/PUT/DELETE | `/api/libros` (+`/{id}`) | CRUD Libro |
| GET/POST/PUT/DELETE | `/api/clientes` (+`/{id}`) | CRUD Cliente |
| POST | `/api/reservas` | Registrar reserva (cliente + ≥1 detalle) |
| GET | `/api/reservas` | Listar reservas (fecha, cliente, libros) |
| GET | `/api/reservas/cliente/{id}` | Reservas de un cliente |

---

## 7. Riesgos y mitigación

| Riesgo | Mitigación |
|---|---|
| Maven 3.6.3 incompatible con Spring Boot 4 | Usar wrapper `mvnw` (Maven 3.9 embebido) |
| Java 17 vs baseline de SB 4 | Verificar en el primer `mvn package`; si exige JDK ≥21, instalarlo |
| Secretos de Supabase en el repo | Solo variables de entorno; revisar `git status` antes de cada commit |
| Versiones recientes con cambios API | Verificar docs de Spring Boot 4 / Angular 22 durante la implementación |

---

*Plan elaborado antes de iniciar la implementación (28/12/2026). Estado actual: ✅ Fases 0–5 completadas + Supabase en la nube (E2E 22/22) + repo público — pendiente smoke de UI.* 

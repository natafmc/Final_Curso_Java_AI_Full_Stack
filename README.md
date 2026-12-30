# Sistema de Reserva de Libros — Biblioteca

Trabajo final del curso **Java AI Full Stack (MITOCODE)**: aplicación Full Stack para registrar libros, clientes, categorías y reservas de uno o más libros.

| Componente | Tecnología |
|---|---|
| Backend | Spring Boot **4.2.1** (Java 17) — REST + JSON |
| Frontend | Angular **22** — consumiendo el API REST |
| Base de datos | PostgreSQL (**Supabase**) |
| Specs y Agentes IA | `docs/specs/`, `docs/agents/` |

## Estructura del repositorio

```
.
├── backend/            # API REST (Spring Boot + Maven wrapper)
├── frontend/           # SPA (Angular)
├── docs/
│   ├── specs/          # Specs de funcionalidades (creadas antes de implementar)
│   ├── agents/         # Definición de agentes de IA usados en el desarrollo
│   └── schema.sql      # Script opcional de tablas + datos de ejemplo (Supabase)
├── PLAN.md             # Plan de elaboración del trabajo
└── README.md
```

## Requisitos

- **JDK 17+** (probado con OpenJDK 17)
- **Maven 3.6.3+** (o usar el wrapper `mvnw` incluido)
- **Node.js 22+** y npm
- Una cuenta [**Supabase**](https://supabase.com) (proyecto gratuito)

---

## 1. Configurar la base de datos (Supabase)

1. Crea un proyecto en Supabase.
2. En el Dashboard, haz clic en **Connect** → elige **Transaction pooler** y copia la URI.
3. Extrae los valores para las variables de entorno (ajusta `prepareThreshold=0`, requerido por el pooler en modo transacción):

```
DB_URL=jdbc:postgresql://aws-0-<INDEX>-<REGION>.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
DB_USER=postgres.<PROJECT-REF>
DB_PASSWORD=<password>
```

### URI usada en este proyecto

Conexión verificada contra la base de datos del trabajo (Supabase, **Transaction pooler**):

```
DB_URL=jdbc:postgresql://aws-0-us-west-2.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
DB_USER=postgres.qmibhtjxlmytktvtlpho
DB_PASSWORD=<password>          # ⚠️ solo en tu entorno local — nunca se committea
```

- **Host (pooler):** `aws-0-us-west-2.pooler.supabase.com`
- **Puerto:** `6543` (Transaction pooler; la direct connection usa `5432`)
- **Base:** `postgres`
- **Usuario:** `postgres.qmibhtjxlmytktvtlpho` (usuario `postgres.<PROJECT-REF>` propio del pooler)

> ⚠️ La contraseña **no** está documentada en este repositorio ni en el historial de git: se pasa exclusivamente como variable de entorno `DB_PASSWORD` al ejecutar el backend.

> ⚠️ Detalles importantes:
> - En el **pooler** el usuario **no** es `postgres`, sino `postgres.<PROJECT-REF>` (ej: `postgres.qmibhtjxlmytktvtlpho`).
> - El host del pooler **no se puede deducir de la región**: cópialo siempre del diálogo *Connect*.
> - `prepareThreshold=0` desactiva prepared statements, que el pooler en modo transacción no soporta.
> - La *direct connection* (`db.<PROJECT-REF>.supabase.co`) es **IPv6-only** en el plan gratuito: si tu red no tiene IPv6, usa el pooler.

> ⚠️ **Nunca** subas estas credenciales al repositorio. Guárdalas solo en tu entorno local.

Opcional: ejecuta `docs/schema.sql` en el **SQL Editor** de Supabase para crear las tablas manualmente y cargar datos de ejemplo (si no, el backend las crea automáticamente con `ddl-auto=update`).

### Alternativa: PostgreSQL local con Docker

Si quieres probar sin crear el proyecto en Supabase:

```bash
docker run -d --name biblioteca-pg \
  -e POSTGRES_DB=biblioteca -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 postgres:17-alpine

# y al arrancar el backend:
$env:DB_URL="jdbc:postgresql://localhost:5432/biblioteca"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
```

---

## 2. Ejecutar el backend

```bash
cd backend

# Windows (PowerShell)
$env:DB_URL="jdbc:postgresql://<host>:<port>/<db>?sslmode=require"
$env:DB_USER="<usuario>"
$env:DB_PASSWORD="<password>"

./mvnw spring-boot:run        # Linux/Mac
# o: mvnw.cmd spring-boot:run # Windows
```

El API queda en `http://localhost:8080`.

### Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| GET/POST/PUT/DELETE | `/api/categorias` (`/{id}`) | CRUD de categorías |
| GET/POST/PUT/DELETE | `/api/libros` (`/{id}`) | CRUD de libros |
| GET/POST/PUT/DELETE | `/api/clientes` (`/{id}`) | CRUD de clientes |
| POST | `/api/reservas` | Registra una reserva (cliente + ≥1 libros) |
| GET | `/api/reservas` | Lista reservas (fecha, cliente, libros) |
| GET | `/api/reservas/cliente/{id}` | Reservas de un cliente |
| PUT | `/api/reservas/{id}/devolver` | **Milla extra:** devuelve libros de una reserva activa (marca `DEVUELTA`, libros vuelven a `disponible`) |

---

## 3. Ejecutar el frontend

```bash
cd frontend
npm install
npm start
```

Abre `http://localhost:4200` (el backend permite CORS desde este origen).

---

## 4. Tests

```bash
cd backend && ./mvnw test     # tests unitarios + contrato HTTP + contexto
cd frontend && npm test       # tests de Angular
```

Los tests del backend usan **H2 en memoria** (perfil `test`) y no requieren Supabase.

Estado: **backend 19/19 ✔** (incluye 6 tests de devolución) · **frontend 2/2 ✔** (vitest).

## 5. Especificaciones y Agentes de IA

- **Spec:** [`docs/specs/spec-reserva.md`](docs/specs/spec-reserva.md) — contrato del registro de reservas, creada *antes* de implementar la funcionalidad.
- **Spec:** [`docs/specs/spec-devolucion.md`](docs/specs/spec-devolucion.md) — **milla extra:** contrato de la devolución de libros (`PUT /api/reservas/{id}/devolver`).
- **Agente:** [`docs/agents/backend-reviewer-agent.md`](docs/agents/backend-reviewer-agent.md) — agente de revisión del backend con rol, convenciones y checklist.

## 6. Caso de uso rápido

1. Crear una **categoría** → crear un **libro** asociado.
2. Crear un **cliente**.
3. Ir a **Nueva reserva**: elegir el cliente y al menos un libro → *Registrar*.
4. Ver la reserva en el **listado** y los libros marcados como no disponibles.

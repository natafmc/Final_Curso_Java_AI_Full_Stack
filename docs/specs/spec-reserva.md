# Spec: Registro de Reserva de Libros

> **Estado:** aprobada — creada **antes** de implementar la funcionalidad.
> **Autor:** estudiante (asistido por IA)
> **Fecha:** 28-12-2026
> **Relación con la solución:** describe el endpoint `POST /api/reservas` y sus pantallas asociadas en el frontend.

---

## 1. Objetivo

Permitir a un cliente de la biblioteca registrar una reserva de **uno o más libros** en una sola operación, manteniendo la integridad entre la reserva, el cliente y los libros referenciados.

## 2. Actores y contexto

- **Cliente de la biblioteca:** entidad ya registrada en el sistema (debe existir antes de reservar).
- **Libros:** deben existir y estar **disponibles** (`disponible = true`).
- **Reserva:** agrupación de uno o más ítems (DetalleReserva) en una fecha.

## 3. Modelo de datos

```
Cliente (1) ──────< (N) Reserva (1) ──────< (N) DetalleReserva (N) >────── (1) Libro
```

| Entidad | Campos relevantes | Reglas |
|---|---|---|
| Reserva | `id`, `fechaReserva`, `cliente` | `fechaReserva` la asigna el backend (fecha actual); `cliente` obligatorio |
| DetalleReserva | `id`, `reserva`, `libro` | cada detalle apunta a **exactamente un** libro; una reserva tiene **≥ 1** detalle |
| Libro | `id`, `disponible` | solo libros existentes y `disponible = true` |

## 4. Contrato del API

### 4.1 `POST /api/reservas` — Registrar reserva

**Request**

```json
{
  "cliente": { "id": 1 },
  "detalles": [
    { "libro": { "id": 3 } },
    { "libro": { "id": 7 } }
  ]
}
```

- `cliente.id`: obligatorio, debe existir.
- `detalles`: obligatorio, **mínimo 1 elemento**; cada `libro.id` obligatorio.

**Respuesta `201 Created`**

```json
{
  "id": 10,
  "fechaReserva": "2026-12-28",
  "cliente": { "id": 1, "nombres": "Ana", "apellidos": "Pérez", "cedula": "1712345678", "email": "ana@mail.com" },
  "detalles": [
    { "id": 100, "libro": { "id": 3, "titulo": "Clean Code", "autor": "R. Martin", "isbn": "9780132350884", "disponible": false } },
    { "id": 101, "libro": { "id": 7, "titulo": "El Príncipe", "autor": "N. Maquiavelo", "isbn": "9788491050001", "disponible": false } }
  ]
}
```

**Efectos secundarios (transaccionales):**

1. Se crea la Reserva con su fecha.
2. Se crean N `DetalleReserva`.
3. Cada libro referenciado pasa a `disponible = false`.
4. Si **cualquier** paso falla, **todo se revierte** (no quedan reservas a medias).

**Errores:**

| Código | Condición | Ejemplo de cuerpo |
|---|---|---|
| `400` | Body inválido: `cliente` nulo, `detalles` vacío/nulo, `libro` nulo | `{"timestamp":"...","status":400,"errors":{"detalles":"debe tener al menos un libro"}}` |
| `404` | Cliente o libro no existe | `{"status":404,"message":"Libro no encontrado: id=99"}` |
| `409` | Libro no disponible (ya reservado) | `{"status":409,"message":"Libro no disponible: id=7"}` |
| `500` | Error inesperado | `{"status":500,"message":"Error interno"}` |

### 4.2 `GET /api/reservas` — Listar reservas

- `200 OK` con arreglo JSON. Cada elemento incluye mínimo: **fecha, cliente y libros reservados**.
- Orden: `fechaReserva` descendente.
- Sin parámetros; sin errores esperados (si no hay reservas → `[]`).

### 4.3 `GET /api/reservas/cliente/{id}` — Reservas de un cliente

- `200 OK` con arreglo (puede ser `[]` si no tiene reservas).
- `404` si el cliente no existe.

## 5. Reglas de negocio

1. **R1** — Una reserva debe tener al menos un libro (`detalles ≥ 1`).
2. **R2** — Solo se puede reservar un libro con `disponible = true`.
3. **R3** — El cliente debe existir en el sistema.
4. **R4** — Registrar la reserva marca los libros como no disponibles (transacción única).
5. **R5** — La fecha la asigna el servidor; el cliente no la envía.

## 6. Validaciones (`@Valid` / Bean Validation)

| Campo | Anotación |
|---|---|
| `cliente` | `@NotNull` |
| `detalles` | `@NotNull @NotEmpty` |
| cada detalle → `libro` | `@NotNull` |
| cada detalle → `libro.id` | `@NotNull @Positive` |

## 7. Frontend asociado

- **Pantalla `reservas/nueva`:** selector de cliente (dropdown) + checklist de libros con `disponible = true`; botón "Registrar reserva"; mensajes de éxito/error.
- **Pantalla `reservas/listado`:** tabla con fecha, cliente (nombres + apellidos) y libros (títulos), incluye filtro/listado por cliente.

## 8. Criterios de aceptación

- [ ] `POST /api/reservas` con cliente + 2 libros disponibles → `201`, ambos libros quedan `disponible = false`.
- [ ] `POST /api/reservas` sin `detalles` → `400` con mensaje de validación.
- [ ] `POST /api/reservas` con libro inexistente → `404`.
- [ ] `POST /api/reservas` con libro ya reservado → `409`.
- [ ] `POST /api/reservas` con cliente inexistente → `404`.
- [ ] `GET /api/reservas` muestra fecha, cliente y libros.
- [ ] `GET /api/reservas/cliente/{id}` devuelve solo las de ese cliente.
- [ ] Fallo a mitad de registro → ningún detalle persistido (rollback).
- [ ] Desde el frontend: registrar una reserva de 2 libros desde la pantalla y verla reflejada en el listado.

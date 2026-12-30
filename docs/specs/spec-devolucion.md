# Spec: Devolución de Libros (Reserva)

> **Estado:** propuesta — milla extra (no requerida por el `tarea.pdf`).
> **Autor:** estudiante (asistido por IA)
> **Fecha:** 30-12-2026
> **Relación con la solución:** describe el endpoint `PUT /api/reservas/{id}/devolver` y su pantalla asociada en el frontend. Extiende la funcionalidad de `docs/specs/spec-reserva.md`.

---

## 1. Objetivo

Permitir devolver los libros de una reserva registrada, marcando la reserva como `DEVUELTA` y devolviendo los libros al estado `disponible = true` para que otros clientes puedan reservarlos.

---

## 2. Actores y contexto

- **Bibliotecario / usuario del sistema:** usuario que opera el frontend y ejecuta la devolución de una reserva activa.
- **Reserva activa:** una reserva cuyo estado es `ACTIVA` y cuyos libros están marcados como `disponible = false`.
- **Reserva devuelta:** una reserva cuyo estado es `DEVUELTA` y cuyos libros ya volvieron a estar disponibles.

---

## 3. Modelo de datos

```
Cliente (1) ──────< (N) Reserva (1) ──────< (N) DetalleReserva (N) >────── (1) Libro
```

| Entidad | Campos nuevos / modificados | Reglas |
|---------|----------------------------|--------|
| `Reserva` | `estado` (`ACTIVA` \| `DEVUELTA`), `fechaDevolucion` (`LocalDate`, opcional) | `estado` por defecto `ACTIVA` al crear; `fechaDevolucion` se asigna solo al devolver |
| `Libro` | `disponible` (sin cambios) | al devolver, cada libro del detalle pasa a `disponible = true` |

---

## 4. Contrato del API

### 4.1 `PUT /api/reservas/{id}/devolver` — Devolver libros de una reserva

**Parámetros de ruta**

| Parámetro | Tipo | Reglas |
|-----------|------|--------|
| `id` | `Long` | ID de la reserva existente |

**Request body**

- Ninguno (vacío o `{}`).

**Respuesta `200 OK`**

```json
{
  "id": 10,
  "fechaReserva": "2026-12-28",
  "fechaDevolucion": "2026-12-30",
  "estado": "DEVUELTA",
  "cliente": { "id": 1, "nombres": "Ana", "apellidos": "Pérez", "cedula": "1712345678", "email": "ana@mail.com" },
  "detalles": [
    { "id": 100, "libro": { "id": 3, "titulo": "Clean Code", "autor": "R. Martin", "isbn": "9780132350884", "disponible": true } },
    { "id": 101, "libro": { "id": 7, "titulo": "El Príncipe", "autor": "N. Maquiavelo", "isbn": "9788491050001", "disponible": true } }
  ]
}
```

- Cada libro del detalle queda con `disponible = true`.

**Efectos secundarios (transaccionales):**

1. Se valida que la reserva exista.
2. Se valida que `estado == ACTIVA` (si ya es `DEVUELTA` → `409`).
3. Se establece `estado = DEVUELTA` y `fechaDevolucion = fecha actual`.
4. Cada libro del detalle pasa a `disponible = true`.
5. Si **cualquier** paso falla, **todo se revierte** (rollback).

**Errores:**

| Código | Condición | Ejemplo de cuerpo |
|--------|-----------|-------------------|
| `404` | Reserva no encontrada | `{"status":404,"message":"Reserva no encontrada: id=99"}` |
| `409` | Reserva ya está devuelta | `{"status":409,"message":"La reserva ya fue devuelta: id=10"}` |
| `500` | Error inesperado | `{"status":500,"message":"Error interno"}` |

---

## 5. Reglas de negocio

1. **R1** — Solo se puede devolver una reserva con `estado == ACTIVA`.
2. **R2** — Devolver una reserva marca todos sus libros como `disponible = true`.
3. **R3** — La fecha de devolución la asigna el servidor.
4. **R4** — Una reserva ya devuelta no se puede devolver dos veces (`409`).
5. **R5** — Toda la operación es transacional (rollback ante cualquier fallo).

---

## 6. Frontend asociado

- **Pantalla `reservas/listado`:** tabla existente con una columna nueva **"Estado"** que muestra `ACTIVA` o `DEVUELTA`, y un botón **"Devolver"** solo visible para reservas en estado `ACTIVA`. Al hacer clic, llama a `PUT /api/reservas/{id}/devolver` y actualiza la fila sin recargar la página.

---

## 7. Criterios de aceptación

- [ ] `PUT /api/reservas/{id}/devolver` con reserva activa → `200`, `estado = "DEVUELTA"`, libros vuelven a `disponible = true`.
- [ ] `PUT /api/reservas/{id}/devolver` con reserva inexistente → `404`.
- [ ] `PUT /api/reservas/{id}/devolver` con reserva ya devuelta → `409`.
- [ ] Operación transacional: si falla a mitad, ningún cambio persiste.
- [ ] Desde el frontend: el botón "Devolver" solo aparece en reservas `ACTIVA` y al hacer clic la reserva pasa a `DEVUELTA`.

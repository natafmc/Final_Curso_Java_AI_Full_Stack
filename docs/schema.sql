-- ============================================================
-- Sistema de Reserva de Libros — Schema + datos de ejemplo
-- Opcional: si no ejecutas esto, el backend crea las tablas
-- automáticamente (spring.jpa.hibernate.ddl-auto=update).
-- Ejecutar en el SQL Editor de Supabase.
-- ============================================================

CREATE TABLE IF NOT EXISTS categorias (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255),
    estado      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS libros (
    id           BIGSERIAL PRIMARY KEY,
    titulo       VARCHAR(255) NOT NULL,
    autor        VARCHAR(255) NOT NULL,
    isbn         VARCHAR(255) UNIQUE,
    disponible   BOOLEAN NOT NULL DEFAULT TRUE,
    categoria_id BIGINT NOT NULL REFERENCES categorias (id)
);

CREATE TABLE IF NOT EXISTS clientes (
    id        BIGSERIAL PRIMARY KEY,
    nombres   VARCHAR(255) NOT NULL,
    apellidos VARCHAR(255) NOT NULL,
    cedula    VARCHAR(255) NOT NULL UNIQUE,
    email     VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS reservas (
    id            BIGSERIAL PRIMARY KEY,
    fecha_reserva DATE NOT NULL,
    cliente_id    BIGINT NOT NULL REFERENCES clientes (id)
);

CREATE TABLE IF NOT EXISTS detalles_reserva (
    id         BIGSERIAL PRIMARY KEY,
    reserva_id BIGINT NOT NULL REFERENCES reservas (id),
    libro_id   BIGINT NOT NULL REFERENCES libros (id)
);

-- ---- Datos de ejemplo ----
INSERT INTO categorias (nombre, descripcion, estado) VALUES
    ('Programación', 'Libros de desarrollo de software', TRUE),
    ('Literatura', 'Clásicos y narrativa', TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO libros (titulo, autor, isbn, disponible, categoria_id) VALUES
    ('Clean Code', 'Robert C. Martin', '9780132350884', TRUE, 1),
    ('Effective Java', 'Joshua Bloch', '9780134685991', TRUE, 1),
    ('El Príncipe', 'Nicolás Maquiavelo', '9788491050001', TRUE, 2)
ON CONFLICT DO NOTHING;

INSERT INTO clientes (nombres, apellidos, cedula, email) VALUES
    ('Ana', 'Pérez', '1712345678', 'ana@correo.com'),
    ('Luis', 'García', '1809876543', 'luis@correo.com')
ON CONFLICT DO NOTHING;

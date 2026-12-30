// Modelos compartidos — espejo de los DTO del backend (docs/specs/spec-reserva.md)

export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string;
  estado: boolean;
}

export interface CategoriaResumen {
  id: number;
  nombre: string;
}

export interface Libro {
  id: number;
  titulo: string;
  autor: string;
  isbn: string;
  disponible: boolean;
  categoria: CategoriaResumen;
}

export interface Cliente {
  id: number;
  nombres: string;
  apellidos: string;
  cedula: string;
  email?: string;
}

export interface LibroResumen {
  id: number;
  titulo: string;
  autor: string;
  isbn: string;
  disponible: boolean;
}

export interface DetalleReserva {
  id: number;
  libro: LibroResumen;
}

export interface Reserva {
  id: number;
  fechaReserva: string;
  fechaDevolucion?: string;
  estado: 'ACTIVA' | 'DEVUELTA';
  cliente: Cliente;
  detalles: DetalleReserva[];
}

// ---- Requests (bodies enviados al backend) ----

export interface CategoriaRequest {
  nombre: string;
  descripcion?: string;
  estado: boolean;
}

export interface LibroRequest {
  titulo: string;
  autor: string;
  isbn: string;
  disponible: boolean;
  categoria: { id: number } | null;
}

export interface ClienteRequest {
  nombres: string;
  apellidos: string;
  cedula: string;
  email?: string;
}

export interface ReservaRequest {
  cliente: { id: number };
  detalles: { libro: { id: number } }[];
}

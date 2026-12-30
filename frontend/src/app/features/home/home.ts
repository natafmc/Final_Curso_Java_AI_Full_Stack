import { Component, OnInit, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LibroService } from '../../core/libro.service';
import { ReservaService } from '../../core/reserva.service';
import { Libro, Reserva } from '../../core/models';
import { IconComponent } from '../../shared/icon';

/**
 * Página de inicio: Hero, buscador de libros y listado de reservas activas
 * con opción de devolución (milla extra).
 */
@Component({
  selector: 'app-home',
  imports: [ReactiveFormsModule, RouterLink, IconComponent],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class HomeComponent implements OnInit {

  libros = signal<Libro[]>([]);
  librosFiltrados = signal<Libro[]>([]);
  reservasActivas = signal<Reserva[]>([]);
  error = signal('');
  mensaje = signal('');

  busqueda = new FormControl('');

  constructor(
    private libroService: LibroService,
    private reservaService: ReservaService,
  ) {}

  ngOnInit(): void {
    this.cargarLibros();
    this.cargarReservasActivas();

    this.busqueda.valueChanges.subscribe((valor) => this.filtrarLibros(valor ?? ''));
  }

  cargarLibros(): void {
    this.libroService.listar().subscribe({
      next: (datos) => {
        this.libros.set(datos);
        this.librosFiltrados.set(datos);
      },
      error: (msg) => this.error.set(msg),
    });
  }

  cargarReservasActivas(): void {
    this.reservaService.listar().subscribe({
      next: (datos) => {
        // Solo mostrar reservas en estado ACTIVA (o sin estado definido)
        this.reservasActivas.set(datos.filter((r) => r.estado === 'ACTIVA' || !r.estado));
      },
      error: (msg) => this.error.set(msg),
    });
  }

  filtrarLibros(texto: string): void {
    const t = texto.toLowerCase().trim();
    if (!t) {
      this.librosFiltrados.set(this.libros());
      return;
    }
    this.librosFiltrados.set(
      this.libros().filter((l) =>
        l.titulo.toLowerCase().includes(t) || l.autor.toLowerCase().includes(t),
      ),
    );
  }

  /** Devuelve los libros de una reserva activa y actualiza el listado. */
  devolver(reservaId: number): void {
    this.reservaService.devolver(reservaId).subscribe({
      next: () => {
        this.mensaje.set('Reserva #' + reservaId + ' devuelta correctamente.');
        this.cargarReservasActivas();
        this.cargarLibros(); // los libros vuelven a disponible
      },
      error: (msg) => this.error.set(msg),
    });
  }

  private limpiarMensajes(): void {
    this.error.set('');
    this.mensaje.set('');
  }
}

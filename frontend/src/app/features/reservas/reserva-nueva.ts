import { Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClienteService } from '../../core/cliente.service';
import { LibroService } from '../../core/libro.service';
import { ReservaService } from '../../core/reserva.service';
import { Cliente, Libro, Reserva } from '../../core/models';
import { IconComponent } from '../../shared/icon';

/**
 * Pantalla para registrar una reserva: seleccionar un cliente
 * y uno o más libros disponibles (ver docs/specs/spec-reserva.md §7).
 */
@Component({
  selector: 'app-reserva-nueva',
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './reserva-nueva.html',
})
export class ReservaNuevaComponent implements OnInit {

  clientes = signal<Cliente[]>([]);
  librosDisponibles = signal<Libro[]>([]);
  error = signal('');
  mensaje = signal('');
  reservaCreada = signal<Reserva | null>(null);

  form = new FormGroup({
    clienteId: new FormControl<number | null>(null, { validators: [Validators.required] }),
    libroIds: new FormControl<number[]>([], { validators: [Validators.required] }),
  });

  constructor(
    private clienteService: ClienteService,
    private libroService: LibroService,
    private reservaService: ReservaService,
  ) {}

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (datos) => this.clientes.set(datos),
      error: (msg) => this.error.set(msg),
    });
    this.cargarLibros();
  }

  cargarLibros(): void {
    this.libroService.listar().subscribe({
      next: (datos) => this.librosDisponibles.set(datos.filter((l) => l.disponible)),
      error: (msg) => this.error.set(msg),
    });
  }

  /** Alterna la selección de un libro desde la lista de checkboxes. */
  alternarLibro(id: number, marcado: boolean): void {
    const actual = this.form.controls.libroIds.value ?? [];
    const siguiente = marcado ? [...actual, id] : actual.filter((x) => x !== id);
    this.form.controls.libroIds.setValue(siguiente);
  }

  estaSeleccionado(id: number): boolean {
    return (this.form.controls.libroIds.value ?? []).includes(id);
  }

  registrar(): void {
    if (this.form.invalid) return;
    this.limpiarMensajes();

    const { clienteId, libroIds } = this.form.getRawValue();
    const request = {
      cliente: { id: clienteId as number },
      detalles: (libroIds ?? []).map((id) => ({ libro: { id } })),
    };

    this.reservaService.registrar(request).subscribe({
      next: (reserva) => {
        this.reservaCreada.set(reserva);
        this.mensaje.set('Reserva #' + reserva.id + ' registrada correctamente.');
        this.form.reset({ clienteId: null, libroIds: [] });
        this.cargarLibros();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  private limpiarMensajes(): void {
    this.error.set('');
    this.mensaje.set('');
    this.reservaCreada.set(null);
  }
}

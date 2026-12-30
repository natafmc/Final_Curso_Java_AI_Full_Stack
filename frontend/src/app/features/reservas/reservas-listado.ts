import { Component, OnInit, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ClienteService } from '../../core/cliente.service';
import { ReservaService } from '../../core/reserva.service';
import { Cliente, Reserva } from '../../core/models';
import { IconComponent } from '../../shared/icon';

/**
 * Listado de reservas: fecha, cliente y libros reservados.
 * Permite filtrar por un cliente específico.
 */
@Component({
  selector: 'app-reservas-listado',
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './reservas-listado.html',
})
export class ReservasListadoComponent implements OnInit {

  reservas = signal<Reserva[]>([]);
  clientes = signal<Cliente[]>([]);
  error = signal('');

  filtroCliente = new FormControl<number | 'todos' | null>('todos');

  constructor(
    private reservaService: ReservaService,
    private clienteService: ClienteService,
  ) {}

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (datos) => this.clientes.set(datos),
      error: (msg) => this.error.set(msg),
    });

    this.filtroCliente.valueChanges.subscribe((valor) => this.cargar(valor));

    this.cargar('todos');
  }

  cargar(filtro: number | 'todos' | null): void {
    this.error.set('');
    const peticion = typeof filtro === 'number'
      ? this.reservaService.listarPorCliente(filtro)
      : this.reservaService.listar();

    peticion.subscribe({
      next: (datos) => this.reservas.set(datos),
      error: (msg) => this.error.set(msg),
    });
  }

  /** Devuelve los libros de una reserva activa y actualiza el listado. */
  devolver(reservaId: number): void {
    this.reservaService.devolver(reservaId).subscribe({
      next: () => this.cargar(this.filtroCliente.value ?? 'todos'),
      error: (msg) => this.error.set(msg),
    });
  }
}

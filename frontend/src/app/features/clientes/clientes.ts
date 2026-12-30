import { Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClienteService } from '../../core/cliente.service';
import { Cliente } from '../../core/models';
import { IconComponent } from '../../shared/icon';

@Component({
  selector: 'app-clientes',
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './clientes.html',
})
export class ClientesComponent implements OnInit {

  clientes = signal<Cliente[]>([]);
  error = signal('');
  mensaje = signal('');
  editandoId = signal<number | null>(null);

  form = new FormGroup({
    nombres: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    apellidos: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    cedula: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.email] }),
  });

  constructor(private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.limpiarMensajes();
    this.clienteService.listar().subscribe({
      next: (datos) => this.clientes.set(datos),
      error: (msg) => this.error.set(msg),
    });
  }

  guardar(): void {
    if (this.form.invalid) return;
    this.limpiarMensajes();
    const value = this.form.getRawValue();
    const request = {
      nombres: value.nombres,
      apellidos: value.apellidos,
      cedula: value.cedula,
      email: value.email,
    };

    const id = this.editandoId();
    const accion = id === null
      ? this.clienteService.crear(request)
      : this.clienteService.actualizar(id, request);

    accion.subscribe({
      next: () => {
        this.mensaje.set(id === null ? 'Cliente registrado correctamente.' : 'Cliente actualizado correctamente.');
        this.form.reset({ nombres: '', apellidos: '', cedula: '', email: '' });
        this.editandoId.set(null);
        this.cargar();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  editar(cliente: Cliente): void {
    this.limpiarMensajes();
    this.editandoId.set(cliente.id);
    this.form.setValue({
      nombres: cliente.nombres,
      apellidos: cliente.apellidos,
      cedula: cliente.cedula,
      email: cliente.email ?? '',
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ nombres: '', apellidos: '', cedula: '', email: '' });
    this.limpiarMensajes();
  }

  eliminar(id: number): void {
    if (!confirm('¿Eliminar el cliente #' + id + '?')) return;
    this.limpiarMensajes();
    this.clienteService.eliminar(id).subscribe({
      next: () => {
        this.mensaje.set('Cliente eliminado.');
        this.cargar();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  private limpiarMensajes(): void {
    this.error.set('');
    this.mensaje.set('');
  }
}

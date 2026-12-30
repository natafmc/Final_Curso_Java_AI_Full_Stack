import { Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriaService } from '../../core/categoria.service';
import { Categoria } from '../../core/models';
import { IconComponent } from '../../shared/icon';

@Component({
  selector: 'app-categorias',
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './categorias.html',
})
export class CategoriasComponent implements OnInit {

  categorias = signal<Categoria[]>([]);
  error = signal('');
  mensaje = signal('');
  editandoId = signal<number | null>(null);

  form = new FormGroup({
    nombre: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    descripcion: new FormControl('', { nonNullable: true }),
    estado: new FormControl(true, { nonNullable: true }),
  });

  constructor(private categoriaService: CategoriaService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.limpiarMensajes();
    this.categoriaService.listar().subscribe({
      next: (datos) => this.categorias.set(datos),
      error: (msg) => this.error.set(msg),
    });
  }

  guardar(): void {
    if (this.form.invalid) return;
    this.limpiarMensajes();
    const value = this.form.getRawValue();
    const request = {
      nombre: value.nombre,
      descripcion: value.descripcion,
      estado: value.estado,
    };

    const id = this.editandoId();
    const accion = id === null
      ? this.categoriaService.crear(request)
      : this.categoriaService.actualizar(id, request);

    accion.subscribe({
      next: () => {
        this.mensaje.set(id === null ? 'Categoría creada correctamente.' : 'Categoría actualizada correctamente.');
        this.form.reset({ nombre: '', descripcion: '', estado: true });
        this.editandoId.set(null);
        this.cargar();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  editar(categoria: Categoria): void {
    this.limpiarMensajes();
    this.editandoId.set(categoria.id);
    this.form.setValue({
      nombre: categoria.nombre,
      descripcion: categoria.descripcion ?? '',
      estado: categoria.estado,
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ nombre: '', descripcion: '', estado: true });
    this.limpiarMensajes();
  }

  eliminar(id: number): void {
    if (!confirm('¿Eliminar la categoría #' + id + '?')) return;
    this.limpiarMensajes();
    this.categoriaService.eliminar(id).subscribe({
      next: () => {
        this.mensaje.set('Categoría eliminada.');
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

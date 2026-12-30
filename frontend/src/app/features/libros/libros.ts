import { Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriaService } from '../../core/categoria.service';
import { LibroService } from '../../core/libro.service';
import { Categoria, Libro } from '../../core/models';
import { IconComponent } from '../../shared/icon';

@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './libros.html',
})
export class LibrosComponent implements OnInit {

  libros = signal<Libro[]>([]);
  categorias = signal<Categoria[]>([]);
  error = signal('');
  mensaje = signal('');
  editandoId = signal<number | null>(null);

  form = new FormGroup({
    titulo: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    autor: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    isbn: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    categoriaId: new FormControl<number | null>(null, { validators: [Validators.required] }),
    disponible: new FormControl(true, { nonNullable: true }),
  });

  constructor(
    private libroService: LibroService,
    private categoriaService: CategoriaService,
  ) {}

  ngOnInit(): void {
    this.cargarLibros();
    this.cargarCategorias();
  }

  cargarLibros(): void {
    this.limpiarMensajes();
    this.libroService.listar().subscribe({
      next: (datos) => this.libros.set(datos),
      error: (msg) => this.error.set(msg),
    });
  }

  private cargarCategorias(): void {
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
      titulo: value.titulo,
      autor: value.autor,
      isbn: value.isbn,
      disponible: value.disponible,
      categoria: { id: value.categoriaId as number },
    };

    const id = this.editandoId();
    const accion = id === null
      ? this.libroService.crear(request)
      : this.libroService.actualizar(id, request);

    accion.subscribe({
      next: () => {
        this.mensaje.set(id === null ? 'Libro registrado correctamente.' : 'Libro actualizado correctamente.');
        this.form.reset({ titulo: '', autor: '', isbn: '', categoriaId: null, disponible: true });
        this.editandoId.set(null);
        this.cargarLibros();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  editar(libro: Libro): void {
    this.limpiarMensajes();
    this.editandoId.set(libro.id);
    this.form.setValue({
      titulo: libro.titulo,
      autor: libro.autor,
      isbn: libro.isbn,
      categoriaId: libro.categoria.id,
      disponible: libro.disponible,
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ titulo: '', autor: '', isbn: '', categoriaId: null, disponible: true });
    this.limpiarMensajes();
  }

  eliminar(id: number): void {
    if (!confirm('¿Eliminar el libro #' + id + '?')) return;
    this.limpiarMensajes();
    this.libroService.eliminar(id).subscribe({
      next: () => {
        this.mensaje.set('Libro eliminado.');
        this.cargarLibros();
      },
      error: (msg) => this.error.set(msg),
    });
  }

  private limpiarMensajes(): void {
    this.error.set('');
    this.mensaje.set('');
  }
}

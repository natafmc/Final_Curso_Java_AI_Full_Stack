import { Routes } from '@angular/router';
import { CategoriasComponent } from './features/categorias/categorias';
import { ClientesComponent } from './features/clientes/clientes';
import { LibrosComponent } from './features/libros/libros';
import { ReservaNuevaComponent } from './features/reservas/reserva-nueva';
import { ReservasListadoComponent } from './features/reservas/reservas-listado';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'libros' },
  { path: 'libros', component: LibrosComponent, title: 'Libros' },
  { path: 'clientes', component: ClientesComponent, title: 'Clientes' },
  { path: 'categorias', component: CategoriasComponent, title: 'Categorías' },
  { path: 'reservas', component: ReservasListadoComponent, title: 'Reservas' },
  { path: 'reservas/nueva', component: ReservaNuevaComponent, title: 'Nueva reserva' },
  { path: '**', redirectTo: 'libros' },
];

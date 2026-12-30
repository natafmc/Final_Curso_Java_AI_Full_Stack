import { Routes } from '@angular/router';
import { CategoriasComponent } from './features/categorias/categorias';
import { ClientesComponent } from './features/clientes/clientes';
import { HomeComponent } from './features/home/home';
import { LibrosComponent } from './features/libros/libros';
import { ReservaNuevaComponent } from './features/reservas/reserva-nueva';
import { ReservasListadoComponent } from './features/reservas/reservas-listado';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomeComponent, title: 'Inicio' },
  { path: 'libros', component: LibrosComponent, title: 'Libros' },
  { path: 'clientes', component: ClientesComponent, title: 'Clientes' },
  { path: 'categorias', component: CategoriasComponent, title: 'Categorías' },
  { path: 'reservas', component: ReservasListadoComponent, title: 'Reservas' },
  { path: 'reservas/nueva', component: ReservaNuevaComponent, title: 'Nueva reserva' },
  { path: '**', redirectTo: '' },
];

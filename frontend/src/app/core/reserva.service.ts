import { Injectable } from '@angular/core';
import { catchError } from 'rxjs';
import { ApiService } from './api.service';
import { Reserva, ReservaRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ReservaService extends ApiService {

  /** Registra una reserva con uno o más libros (POST /api/reservas). */
  registrar(request: ReservaRequest) {
    return this.http.post<Reserva>(`${this.baseUrl}/reservas`, request)
      .pipe(catchError(this.handleError));
  }

  /** Listado general: fecha, cliente y libros reservados. */
  listar() {
    return this.http.get<Reserva[]>(`${this.baseUrl}/reservas`)
      .pipe(catchError(this.handleError));
  }

  /** Reservas de un cliente específico. */
  listarPorCliente(clienteId: number) {
    return this.http.get<Reserva[]>(`${this.baseUrl}/reservas/cliente/${clienteId}`)
      .pipe(catchError(this.handleError));
  }

  /** Devuelve los libros de una reserva activa (PUT /api/reservas/{id}/devolver). */
  devolver(reservaId: number) {
    return this.http.put<Reserva>(`${this.baseUrl}/reservas/${reservaId}/devolver`, null)
      .pipe(catchError(this.handleError));
  }
}

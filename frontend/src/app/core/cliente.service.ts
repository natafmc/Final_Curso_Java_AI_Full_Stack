import { Injectable } from '@angular/core';
import { catchError } from 'rxjs';
import { ApiService } from './api.service';
import { Cliente, ClienteRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ClienteService extends ApiService {

  listar() {
    return this.http.get<Cliente[]>(`${this.baseUrl}/clientes`)
      .pipe(catchError(this.handleError));
  }

  crear(request: ClienteRequest) {
    return this.http.post<Cliente>(`${this.baseUrl}/clientes`, request)
      .pipe(catchError(this.handleError));
  }

  actualizar(id: number, request: ClienteRequest) {
    return this.http.put<Cliente>(`${this.baseUrl}/clientes/${id}`, request)
      .pipe(catchError(this.handleError));
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/clientes/${id}`)
      .pipe(catchError(this.handleError));
  }
}

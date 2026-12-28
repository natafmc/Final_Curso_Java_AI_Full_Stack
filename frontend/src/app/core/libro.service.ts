import { Injectable } from '@angular/core';
import { catchError } from 'rxjs';
import { ApiService } from './api.service';
import { Libro, LibroRequest } from './models';

@Injectable({ providedIn: 'root' })
export class LibroService extends ApiService {

  listar() {
    return this.http.get<Libro[]>(`${this.baseUrl}/libros`)
      .pipe(catchError(this.handleError));
  }

  crear(request: LibroRequest) {
    return this.http.post<Libro>(`${this.baseUrl}/libros`, request)
      .pipe(catchError(this.handleError));
  }

  actualizar(id: number, request: LibroRequest) {
    return this.http.put<Libro>(`${this.baseUrl}/libros/${id}`, request)
      .pipe(catchError(this.handleError));
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/libros/${id}`)
      .pipe(catchError(this.handleError));
  }
}

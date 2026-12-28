import { Injectable } from '@angular/core';
import { catchError } from 'rxjs';
import { ApiService } from './api.service';
import { Categoria, CategoriaRequest } from './models';

@Injectable({ providedIn: 'root' })
export class CategoriaService extends ApiService {

  listar() {
    return this.http.get<Categoria[]>(`${this.baseUrl}/categorias`)
      .pipe(catchError(this.handleError));
  }

  crear(request: CategoriaRequest) {
    return this.http.post<Categoria>(`${this.baseUrl}/categorias`, request)
      .pipe(catchError(this.handleError));
  }

  actualizar(id: number, request: CategoriaRequest) {
    return this.http.put<Categoria>(`${this.baseUrl}/categorias/${id}`, request)
      .pipe(catchError(this.handleError));
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/categorias/${id}`)
      .pipe(catchError(this.handleError));
  }
}

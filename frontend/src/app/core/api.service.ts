import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';

/**
 * Base común de los servicios: apunta al backend en local
 * y traduce los errores del API (que siguen el formato de
 * GlobalExceptionHandler) a mensajes legibles para la UI.
 */
export abstract class ApiService {
  protected readonly http = inject(HttpClient);
  protected readonly baseUrl = 'http://localhost:8080/api';

  protected readonly handleError = (err: HttpErrorResponse): Observable<never> => {
    let message = 'Error inesperado al comunicarse con el servidor';
    const body = err.error;
    if (body && typeof body === 'object') {
      const parts: string[] = [];
      if (body.message) parts.push(body.message);
      if (body.errors) parts.push(Object.values(body.errors).join(' | '));
      if (parts.length) message = parts.join(' — ');
    } else if (typeof body === 'string' && body.trim()) {
      message = body;
    }
    return throwError(() => message);
  };
}

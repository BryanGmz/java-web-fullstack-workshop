import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { FilaPrestamo } from './modelos';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/reportes`;

  prestamos(desde: string, hasta: string): Observable<FilaPrestamo[]> {
    return this.http.get<FilaPrestamo[]>(`${this.url}/prestamos`, { params: filtros(desde, hasta) });
  }

  // responseType 'blob': la respuesta es un archivo, no JSON
  prestamosPdf(desde: string, hasta: string): Observable<Blob> {
    return this.http.get(`${this.url}/prestamos/pdf`, {
      params: filtros(desde, hasta),
      responseType: 'blob',
    });
  }

  // No lleva id: el backend lo toma del token
  carnePdf(): Observable<Blob> {
    return this.http.get(`${this.url}/carne/pdf`, { responseType: 'blob' });
  }
}

// Solo se manda la fecha que el usuario llenó
function filtros(desde: string, hasta: string): HttpParams {
  let params = new HttpParams();
  if (desde) params = params.set('desde', desde);
  if (hasta) params = params.set('hasta', hasta);
  return params;
}

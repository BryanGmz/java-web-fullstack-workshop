import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, of } from 'rxjs';
import { environment } from '../../environments/environment';
import { Libro } from './modelos';

@Injectable({ providedIn: 'root' })
export class LibroService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/libros`;

  buscar(texto: string): Observable<Libro[]> {
    // TODO paso 3: GET a this.url con el parámetro q (HttpParams) cuando hay texto.
    return of([]);
  }
}

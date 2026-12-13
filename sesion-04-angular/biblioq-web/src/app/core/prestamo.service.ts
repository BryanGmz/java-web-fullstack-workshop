import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Prestamo, PrestamoCreado } from './modelos';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);

  misPrestamos(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${environment.apiUrl}/mis-prestamos`);
  }

  registrar(idSocio: number, codigos: string[]): Observable<PrestamoCreado> {
    return this.http.post<PrestamoCreado>(`${environment.apiUrl}/prestamos`, { idSocio, codigos });
  }
}

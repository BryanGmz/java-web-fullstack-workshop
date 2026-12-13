import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, finalize, map, shareReplay, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Rol, Sesion } from './modelos';

const CLAVE = 'biblioq.sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly sesion = signal<Sesion | null>(this.leerGuardada());
  private renovando$: Observable<void> | null = null;

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);

  accessToken(): string | null {
    return this.sesion()?.accessToken ?? null;
  }

  tieneRol(...roles: Rol[]): boolean {
    const u = this.usuario();
    return u !== null && roles.includes(u.rol);
  }

  login(username: string, password: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${this.url}/login`, { username, password })
      .pipe(tap((s) => this.guardar(s)));
  }

  // Si varias peticiones reciben 401 a la vez, todas esperan la misma renovación.
  renovar(): Observable<void> {
    if (!this.renovando$) {
      const refreshToken = this.sesion()?.refreshToken;
      this.renovando$ = this.http.post<Sesion>(`${this.url}/refresh`, { refreshToken }).pipe(
        tap((s) => this.guardar(s)),
        map(() => undefined),
        finalize(() => (this.renovando$ = null)),
        shareReplay(1),
      );
    }
    return this.renovando$;
  }

  logout(): void {
    const refreshToken = this.sesion()?.refreshToken;
    this.limpiar();
    if (refreshToken) {
      this.http.post(`${this.url}/logout`, { refreshToken }).subscribe({ error: () => {} });
    }
  }

  limpiar(): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
  }

  private guardar(s: Sesion): void {
    localStorage.setItem(CLAVE, JSON.stringify(s));
    this.sesion.set(s);
  }

  private leerGuardada(): Sesion | null {
    const texto = localStorage.getItem(CLAVE);
    return texto ? (JSON.parse(texto) as Sesion) : null;
  }
}

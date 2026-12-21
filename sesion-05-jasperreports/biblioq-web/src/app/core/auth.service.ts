import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Rol, Sesion } from './modelos';

const CLAVE = 'biblioq.sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly sesion = signal<Sesion | null>(this.leerGuardada());

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);

  token(): string | null {
    return this.sesion()?.token ?? null;
  }

  tieneRol(...roles: Rol[]): boolean {
    const u = this.usuario();
    return u !== null && roles.includes(u.rol);
  }

  login(username: string, password: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${environment.apiUrl}/auth/login`, { username, password })
      .pipe(tap((s) => this.guardar(s)));
  }

  logout(): void {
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

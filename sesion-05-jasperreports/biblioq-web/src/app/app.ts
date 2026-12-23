import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { ReporteService } from './core/reporte.service';
import { descargar } from './core/descargar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly reportes = inject(ReporteService);

  carne(): void {
    this.reportes.carnePdf().subscribe({
      next: (archivo) => descargar(archivo, 'carne.pdf'),
      error: (err) => alert(`No se pudo generar el carné (error ${err.status})`),
    });
  }

  salir(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}

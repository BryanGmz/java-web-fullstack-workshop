import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ReporteService } from '../../core/reporte.service';
import { FilaPrestamo } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';
import { descargar } from '../../core/descargar';

@Component({
  selector: 'app-reporte-prestamos',
  imports: [ReactiveFormsModule, DatePipe, CurrencyPipe],
  templateUrl: './reporte-prestamos.html',
})
export class ReportePrestamos {
  private readonly servicio = inject(ReporteService);

  readonly filtros = inject(FormBuilder).nonNullable.group({ desde: [''], hasta: [''] });
  readonly filas = signal<FilaPrestamo[]>([]);
  readonly totalMultas = computed(() => this.filas().reduce((suma, f) => suma + f.multa, 0));
  readonly error = signal('');
  readonly consultado = signal(false);

  ver(): void {
    const { desde, hasta } = this.filtros.getRawValue();
    if (!this.fechasValidas(desde, hasta)) return;
    this.servicio.prestamos(desde, hasta).subscribe({
      next: (filas) => {
        this.filas.set(filas);
        this.consultado.set(true);
      },
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }

  pdf(): void {
    const { desde, hasta } = this.filtros.getRawValue();
    if (!this.fechasValidas(desde, hasta)) return;
    this.servicio.prestamosPdf(desde, hasta).subscribe({
      next: (archivo) => descargar(archivo, 'prestamos.pdf'),
      // Con responseType 'blob' el error también llega como Blob: no trae el {"error": ...} legible
      error: (err) => this.error.set(`No se pudo generar el PDF (error ${err.status})`),
    });
  }

  // Las fechas de <input type="date"> llegan como "2026-12-01": se comparan como texto
  private fechasValidas(desde: string, hasta: string): boolean {
    this.error.set('');
    if (desde && hasta && desde > hasta) {
      this.error.set('La fecha inicial no puede ser mayor que la final');
      return false;
    }
    return true;
  }
}

import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { PrestamoService } from '../../core/prestamo.service';
import { Prestamo } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-mis-prestamos',
  imports: [DatePipe],
  templateUrl: './mis-prestamos.html',
})
export class MisPrestamos implements OnInit {
  private readonly servicio = inject(PrestamoService);

  readonly prestamos = signal<Prestamo[]>([]);
  readonly error = signal('');

  ngOnInit(): void {
    this.servicio.misPrestamos().subscribe({
      next: (lista) => this.prestamos.set(lista),
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }
}

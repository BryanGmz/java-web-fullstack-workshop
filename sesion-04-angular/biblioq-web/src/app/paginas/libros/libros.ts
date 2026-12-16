import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { UpperCasePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { LibroService } from '../../core/libro.service';
import { Libro } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule, RouterLink, UpperCasePipe],
  templateUrl: './libros.html',
})
export class Libros implements OnInit {
  private readonly servicio = inject(LibroService);
  protected readonly auth = inject(AuthService);

  readonly filtro = inject(FormBuilder).nonNullable.group({ texto: [''] });
  readonly libros = signal<Libro[]>([]);
  readonly error = signal('');

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.error.set('');
    this.servicio.listar(this.filtro.controls.texto.value).subscribe({
      next: (lista) => this.libros.set(lista),
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }

  eliminar(libro: Libro): void {
    if (!confirm(`¿Eliminar "${libro.titulo}"?`)) {
      return;
    }
    this.servicio.eliminar(libro.id!).subscribe({
      next: () => this.buscar(),
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }
}

import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { LibroService } from '../../core/libro.service';
import { Libro } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-catalogo',
  imports: [ReactiveFormsModule],
  templateUrl: './catalogo.html',
})
export class Catalogo implements OnInit {
  private readonly libros$ = inject(LibroService);

  readonly filtro = inject(FormBuilder).nonNullable.group({ texto: [''] });
  readonly libros = signal<Libro[]>([]);
  readonly cargando = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.libros$.buscar(this.filtro.controls.texto.value).subscribe({
      next: (lista) => {
        this.libros.set(lista);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeDeError(err));
        this.cargando.set(false);
      },
    });
  }
}

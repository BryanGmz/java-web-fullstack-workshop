import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LibroService } from '../../core/libro.service';
import { Categoria } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-libro-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './libro-form.html',
})
export class LibroForm implements OnInit {
  private readonly servicio = inject(LibroService);
  private readonly router = inject(Router);

  // Viene de la ruta libros/:id/editar. En libros/nuevo no existe.
  readonly id = input<string>();

  readonly form = inject(FormBuilder).nonNullable.group({
    isbn: ['', [Validators.required, Validators.pattern(/^(\d{10}|\d{13})$/)]],
    titulo: ['', [Validators.required, Validators.maxLength(200)]],
    editorial: ['', [Validators.required, Validators.maxLength(100)]],
    anio: [2026, [Validators.required, Validators.min(1450), Validators.max(2100)]],
    idCategoria: [0, [Validators.required, Validators.min(1)]],
  });
  readonly categorias = signal<Categoria[]>([]);
  readonly error = signal('');

  ngOnInit(): void {
    this.servicio.categorias().subscribe((lista) => this.categorias.set(lista));
    const id = this.id();
    if (id) {
      this.servicio.buscar(Number(id)).subscribe({
        next: (libro) => this.form.patchValue(libro),
        error: (err) => this.error.set(mensajeDeError(err)),
      });
    }
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const libro = this.form.getRawValue();
    const id = this.id();
    const peticion = id ? this.servicio.actualizar(Number(id), libro) : this.servicio.crear(libro);
    peticion.subscribe({
      next: () => this.router.navigate(['/libros']),
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }

  invalido(campo: keyof typeof this.form.controls): boolean {
    const c = this.form.controls[campo];
    return c.touched && c.invalid;
  }
}

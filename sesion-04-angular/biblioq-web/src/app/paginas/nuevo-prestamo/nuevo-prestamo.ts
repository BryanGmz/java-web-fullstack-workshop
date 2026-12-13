import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormArray, FormBuilder, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { PrestamoService } from '../../core/prestamo.service';
import { PrestamoCreado } from '../../core/modelos';
import { mensajeDeError } from '../../core/errores';

const MAX_COPIAS = 3;

@Component({
  selector: 'app-nuevo-prestamo',
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './nuevo-prestamo.html',
})
export class NuevoPrestamo {
  private readonly servicio = inject(PrestamoService);
  private readonly fb = inject(FormBuilder).nonNullable;

  readonly maxCopias = MAX_COPIAS;
  readonly form = this.fb.group({
    idSocio: [0, [Validators.required, Validators.min(1)]],
    codigos: this.fb.array([this.nuevoCodigo()]),
  });
  readonly resultado = signal<PrestamoCreado | null>(null);
  readonly error = signal('');

  get codigos(): FormArray<FormControl<string>> {
    return this.form.controls.codigos;
  }

  agregar(): void {
    // TODO paso 7: push de un nuevoCodigo() mientras haya menos de MAX_COPIAS.
  }

  quitar(i: number): void {
    // TODO paso 7: removeAt(i) dejando al menos uno.
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { idSocio, codigos } = this.form.getRawValue();
    this.error.set('');
    this.resultado.set(null);
    this.servicio.registrar(idSocio, codigos.map((c) => c.trim().toUpperCase())).subscribe({
      next: (r) => {
        this.resultado.set(r);
        this.form.reset();
        this.codigos.clear();
        this.codigos.push(this.nuevoCodigo());
      },
      error: (err) => this.error.set(mensajeDeError(err)),
    });
  }

  private nuevoCodigo(): FormControl<string> {
    // TODO paso 7: required y el patrón BQ-0000.
    return this.fb.control('');
  }
}

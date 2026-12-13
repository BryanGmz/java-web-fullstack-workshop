import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);

  readonly form = inject(FormBuilder).nonNullable.group({
    // TODO paso 4: Validators.required en los dos y maxLength(40) en username.
    username: [''],
    password: [''],
  });
  readonly error = signal('');
  readonly enviando = signal(false);

  entrar(): void {
    // TODO paso 4: si el form es inválido, markAllAsTouched. Si no, auth.login(username, password):
    // al responder, navegar a ?volver o /catalogo; con error, mostrar mensajeDeError(err).
    this.error.set('TODO paso 4');
  }
}

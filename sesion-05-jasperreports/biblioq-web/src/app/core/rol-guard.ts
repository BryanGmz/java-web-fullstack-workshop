import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

// Solo quien puede gestionar libros entra a crear o editar.
export const rolGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.usuario()) {
    return router.createUrlTree(['/login']);
  }
  if (!auth.tieneRol('ADMIN', 'BIBLIOTECARIO')) {
    return router.createUrlTree(['/libros']);
  }
  return true;
};

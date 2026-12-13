import { CanActivateFn } from '@angular/router';

export const rolGuard: CanActivateFn = (route, state) => {
  // TODO paso 6: sin sesión, a /login?volver=<url>; con un rol que no está en route.data['roles'], a /catalogo.
  return true;
};

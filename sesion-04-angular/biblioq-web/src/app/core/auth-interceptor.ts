import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // TODO paso 5: agregar Authorization: Bearer <accessToken>. Ante un 401 fuera de /auth/,
  // auth.renovar() y repetir la petición una vez; si la renovación falla, limpiar e ir a /login.
  return next(req);
};

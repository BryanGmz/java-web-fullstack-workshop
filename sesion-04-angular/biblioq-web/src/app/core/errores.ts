import { HttpErrorResponse } from '@angular/common/http';

export function mensajeDeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No hay conexión con el servidor';
    }
    return err.error?.error ?? `Error ${err.status}`;
  }
  return 'Error inesperado';
}

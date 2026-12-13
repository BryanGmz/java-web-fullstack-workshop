import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'disponibilidad' })
export class DisponibilidadPipe implements PipeTransform {
  transform(cantidad: number): string {
    // TODO paso 3: 'Sin copias', '1 copia' o 'N copias'.
    return String(cantidad);
  }
}

import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'estadoUbicacion', standalone: true })
export class EstadoUbicacionPipe implements PipeTransform {
  transform(value: string): string {
    return value === 'COMPLETA' ? 'Completa' : 'Incompleta';
  }
}

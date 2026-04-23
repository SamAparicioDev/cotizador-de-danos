import { Pipe, PipeTransform } from '@angular/core';

/**
 * Formats amounts as COP: "$ 1.250.000"
 * Thousands separator = ".", decimal = ","
 * Space between $ and amount (non-breaking).
 */
@Pipe({ name: 'ohsCurrency', standalone: true })
export class OhsCurrencyPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value == null) return '–';
    return '$ ' + value.toLocaleString('es-CO', { maximumFractionDigits: 0 });
  }
}

/**
 * Formats rate percentages: "3,500 %" with one decimal and non-breaking space.
 */
@Pipe({ name: 'ohsPct', standalone: true })
export class OhsPctPipe implements PipeTransform {
  transform(value: number | null | undefined, decimals = 3): string {
    if (value == null) return '–';
    return value.toLocaleString('es-CO', {
      minimumFractionDigits: decimals,
      maximumFractionDigits: decimals,
    }) + '\u00A0%';
  }
}

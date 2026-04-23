import { Directive, HostListener } from '@angular/core';

@Directive({
  selector: '[appCodigoPostal]',
  standalone: true
})
export class CodigoPostalDirective {
  @HostListener('input', ['$event'])
  onInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    input.value = input.value.replace(/\D/g, '').slice(0, 6);
  }
}

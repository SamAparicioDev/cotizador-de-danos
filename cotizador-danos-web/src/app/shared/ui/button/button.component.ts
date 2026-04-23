import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

export type ButtonVariant = 'primary' | 'secondary' | 'ghost' | 'danger';
export type ButtonSize = 'default' | 'sm' | 'lg';

@Component({
  selector: 'button[ohs-btn], a[ohs-btn]',
  standalone: true,
  imports: [CommonModule],
  template: '<ng-content />',
  host: {
    '[class]': 'hostClass',
    '[attr.disabled]': 'disabled || null',
  },
})
export class ButtonComponent {
  @Input() variant: ButtonVariant = 'secondary';
  @Input() size: ButtonSize = 'default';
  @Input() disabled = false;

  get hostClass(): string {
    const classes = ['btn', this.variant];
    if (this.size === 'sm') classes.push('sm');
    if (this.size === 'lg') classes.push('lg');
    return classes.join(' ');
  }
}

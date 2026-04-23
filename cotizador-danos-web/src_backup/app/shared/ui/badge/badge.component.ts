import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

export type BadgeKind = 'draft' | 'quoted' | 'issued' | 'expired' | 'rejected';

@Component({
  selector: 'ohs-badge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span class="badge" [ngClass]="kind">
      <span class="dot"></span>
      <ng-content />
    </span>
  `,
  styles: [':host { display: contents; }'],
})
export class BadgeComponent {
  @Input() kind: BadgeKind = 'draft';
}

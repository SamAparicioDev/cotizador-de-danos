import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';
import { Ubicacion } from '../../../domain/quotes/model/ubicacion.model';

@Component({
  selector: 'app-ubicacion-chip',
  standalone: true,
  imports: [NgClass],
  template: `
    <span class="loc-chip" [ngClass]="{ 'loc-chip--completa': ubicacion.estadoUbicacion === 'COMPLETA', 'loc-chip--incompleta': ubicacion.estadoUbicacion === 'INCOMPLETA' }">
      {{ ubicacion.descripcionUbicacion }}
      <span class="loc-chip__badge">{{ ubicacion.estadoUbicacion === 'COMPLETA' ? 'Completa' : 'Incompleta' }}</span>
    </span>
  `,
  styles: [`
    .loc-chip { display:inline-flex; align-items:center; gap:6px; padding:4px 10px; border-radius:4px; font-size:13px; }
    .loc-chip--completa { background:#e6f4ea; color:#2e7d32; }
    .loc-chip--incompleta { background:#fff3e0; color:#e65100; }
    .loc-chip__badge { font-size:11px; font-weight:600; text-transform:uppercase; }
  `]
})
export class UbicacionChipComponent {
  @Input({ required: true }) ubicacion!: Ubicacion;
}

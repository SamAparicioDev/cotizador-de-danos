import { Component, Input, computed, signal } from '@angular/core';
import { Ubicacion } from '../../../domain/quotes/model/ubicacion.model';

@Component({
  selector: 'app-ubicacion-alertas',
  standalone: true,
  imports: [],
  template: `
    @if (incompletas().length > 0) {
      <div class="ubicacion-alertas">
        <span class="alertas-icon">&#9888;</span>
        <span>{{ incompletas().length }} ubicación(es) incompleta(s). Completa los datos para habilitar el cálculo.</span>
      </div>
    }
  `,
  styles: [`
    .ubicacion-alertas { display:flex; align-items:center; gap:8px; padding:10px 14px; background:#fff3e0; border-left:4px solid #ff9800; border-radius:4px; margin-bottom:12px; color:#e65100; font-size:14px; }
    .alertas-icon { font-size:16px; }
  `]
})
export class UbicacionAlertasComponent {
  private _ubicaciones = signal<Ubicacion[]>([]);

  @Input() set ubicaciones(value: Ubicacion[]) { this._ubicaciones.set(value); }

  incompletas = computed(() => this._ubicaciones().filter(u => u.estadoUbicacion === 'INCOMPLETA'));
}

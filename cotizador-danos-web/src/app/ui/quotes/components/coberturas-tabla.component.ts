import { Component, input, output, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Cobertura, CoberturaDefinicion } from '../../../domain/quotes/model/cobertura.model';
import { Ubicacion } from '../../../domain/quotes/model/ubicacion.model';

export interface GuardarCoberturasEvent {
  ubicacionId: string;
  coberturas: Cobertura[];
  version: number;
}

/**
 * Tabla editable de coberturas por ubicación.
 * Dumb component: recibe datos via inputs, emite via outputs.
 * CRITERIO-1.1, 3.1, 4.1, 5.1
 */
@Component({
  selector: 'app-coberturas-tabla',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="coberturas-tabla">
      @if (loading()) {
        <div class="spinner" role="status">Guardando...</div>
      }

      @for (ubicacion of ubicaciones(); track ubicacion.ubicacionId) {
        <div class="ubicacion-section">
          <div class="loc-chip">
            <span>{{ ubicacion.descripcionUbicacion }}</span>
          </div>

          <table class="data-table">
            <thead>
              <tr>
                <th>Cobertura</th>
                <th>Seleccionar</th>
                <th>Suma Asegurada (COP)</th>
                <th>Deducible</th>
                <th>Tasa Base</th>
                <th>Garantías</th>
              </tr>
            </thead>
            <tbody>
              @for (def of catalogo(); track def.coberturaId) {
                <tr>
                  <td>
                    {{ def.nombre }}
                    @if (def.obligatoria) {
                      <span class="badge-obligatoria" title="Incendio es obligatoria">*</span>
                    }
                  </td>
                  <td>
                    <input
                      type="checkbox"
                      [checked]="estaSeleccionada(ubicacion.ubicacionId, def.coberturaId)"
                      [disabled]="def.obligatoria"
                      [title]="def.obligatoria ? 'Incendio es obligatoria' : ''"
                      (change)="toggleCobertura(ubicacion.ubicacionId, def)"
                      [attr.data-testid]="'chk-' + def.coberturaId + '-' + ubicacion.ubicacionId"
                    />
                  </td>
                  <td>
                    @if (estaSeleccionada(ubicacion.ubicacionId, def.coberturaId)) {
                      <input
                        type="number"
                        [ngModel]="getSumaAsegurada(ubicacion.ubicacionId, def.coberturaId)"
                        (ngModelChange)="setSumaAsegurada(ubicacion.ubicacionId, def.coberturaId, $event)"
                        min="1"
                        placeholder="Ej: 1000000"
                        [attr.data-testid]="'suma-' + def.coberturaId"
                      />
                    }
                  </td>
                  <td>
                    @if (estaSeleccionada(ubicacion.ubicacionId, def.coberturaId)) {
                      <select
                        [ngModel]="getDeducibleTipo(ubicacion.ubicacionId, def.coberturaId)"
                        (ngModelChange)="setDeducibleTipo(ubicacion.ubicacionId, def.coberturaId, $event)">
                        <option value="porcentaje">Porcentaje %</option>
                        <option value="monto">Monto COP</option>
                      </select>
                      <input
                        type="number"
                        [ngModel]="getDeducibleValor(ubicacion.ubicacionId, def.coberturaId)"
                        (ngModelChange)="setDeducibleValor(ubicacion.ubicacionId, def.coberturaId, $event)"
                        min="0"
                        [max]="getDeducibleTipo(ubicacion.ubicacionId, def.coberturaId) === 'porcentaje' ? 100 : null"
                        placeholder="Valor"
                        [attr.data-testid]="'deducible-' + def.coberturaId"
                      />
                    }
                  </td>
                  <td>
                    @if (estaSeleccionada(ubicacion.ubicacionId, def.coberturaId) && def.coberturaId === 'cob-incendio') {
                      <span [class.warning]="getTasaBase(ubicacion.ubicacionId) === null">
                        {{ getTasaBase(ubicacion.ubicacionId) !== null ? (getTasaBase(ubicacion.ubicacionId) + '%') : 'Manual' }}
                      </span>
                    }
                  </td>
                  <td>
                    @if (estaSeleccionada(ubicacion.ubicacionId, def.coberturaId) && def.garantias.length > 0) {
                      @for (gar of def.garantias; track gar.garantiaId) {
                        <label>
                          <input
                            type="checkbox"
                            [checked]="tieneGarantia(ubicacion.ubicacionId, def.coberturaId, gar.garantiaId)"
                            (change)="toggleGarantia(ubicacion.ubicacionId, def.coberturaId, gar.garantiaId)"
                          />
                          {{ gar.nombre }}
                        </label>
                      }
                    } @else if (estaSeleccionada(ubicacion.ubicacionId, def.coberturaId) && def.garantias.length === 0) {
                      <span class="text-muted">Sin garantías disponibles</span>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>

          <button
            class="btn-primary"
            [disabled]="loading()"
            (click)="emitirGuardar(ubicacion.ubicacionId)"
            [attr.data-testid]="'btn-guardar-' + ubicacion.ubicacionId">
            Guardar Configuración
          </button>
        </div>
      }
    </div>
  `,
  styles: [`
    .coberturas-tabla { padding: 1rem; }
    .ubicacion-section { margin-bottom: 2rem; }
    .data-table { width: 100%; border-collapse: collapse; }
    .data-table th, .data-table td { padding: 8px; border: 1px solid #ddd; }
    .loc-chip { display: inline-block; padding: 4px 12px; background: #e3f2fd; border-radius: 16px; margin-bottom: 8px; }
    .badge-obligatoria { color: red; margin-left: 4px; }
    .warning { color: #f57c00; background: #fff3e0; padding: 2px 6px; border-radius: 4px; }
    .text-muted { color: #999; font-size: 0.875rem; }
    input[type=number] { width: 100px; }
    .btn-primary { margin-top: 8px; padding: 8px 16px; background: #1976d2; color: white; border: none; border-radius: 4px; cursor: pointer; }
    .btn-primary:disabled { opacity: 0.6; cursor: not-allowed; }
  `]
})
export class CoberturasTablaComponent {
  readonly ubicaciones = input<Ubicacion[]>([]);
  readonly catalogo = input<CoberturaDefinicion[]>([]);
  readonly loading = input<boolean>(false);
  readonly version = input<number>(1);

  readonly guardar = output<GuardarCoberturasEvent>();

  // Estado reactivo local: mapa ubicacionId -> coberturas seleccionadas
  private readonly coberturasState = signal<Map<string, Cobertura[]>>(new Map());

  estaSeleccionada(ubicacionId: string, coberturaId: string): boolean {
    return this.getCoberturasUbicacion(ubicacionId).some(c => c.coberturaId === coberturaId);
  }

  toggleCobertura(ubicacionId: string, def: CoberturaDefinicion): void {
    if (def.obligatoria) return; // Incendio no se puede deseleccionar

    const coberturas = [...this.getCoberturasUbicacion(ubicacionId)];
    const idx = coberturas.findIndex(c => c.coberturaId === def.coberturaId);

    if (idx >= 0) {
      coberturas.splice(idx, 1);
    } else {
      coberturas.push({
        coberturaId: def.coberturaId,
        nombre: def.nombre,
        sumaAsegurada: 0,
        deducible: { tipo: 'porcentaje', valor: 0 },
        tasaBase: null,
        garantias: []
      });
    }

    this.actualizarUbicacion(ubicacionId, coberturas);
  }

  getSumaAsegurada(ubicacionId: string, coberturaId: string): number {
    return this.getCobertura(ubicacionId, coberturaId)?.sumaAsegurada ?? 0;
  }

  setSumaAsegurada(ubicacionId: string, coberturaId: string, valor: number): void {
    this.actualizarCobertura(ubicacionId, coberturaId, c => ({ ...c, sumaAsegurada: valor }));
  }

  getDeducibleTipo(ubicacionId: string, coberturaId: string): string {
    return this.getCobertura(ubicacionId, coberturaId)?.deducible.tipo ?? 'porcentaje';
  }

  setDeducibleTipo(ubicacionId: string, coberturaId: string, tipo: string): void {
    this.actualizarCobertura(ubicacionId, coberturaId, c => ({
      ...c, deducible: { ...c.deducible, tipo: tipo as 'porcentaje' | 'monto' }
    }));
  }

  getDeducibleValor(ubicacionId: string, coberturaId: string): number {
    return this.getCobertura(ubicacionId, coberturaId)?.deducible.valor ?? 0;
  }

  setDeducibleValor(ubicacionId: string, coberturaId: string, valor: number): void {
    this.actualizarCobertura(ubicacionId, coberturaId, c => ({
      ...c, deducible: { ...c.deducible, valor }
    }));
  }

  getTasaBase(ubicacionId: string): number | null {
    const incendio = this.getCobertura(ubicacionId, 'cob-incendio');
    return incendio?.tasaBase ?? null;
  }

  tieneGarantia(ubicacionId: string, coberturaId: string, garantiaId: string): boolean {
    return this.getCobertura(ubicacionId, coberturaId)?.garantias.includes(garantiaId) ?? false;
  }

  toggleGarantia(ubicacionId: string, coberturaId: string, garantiaId: string): void {
    this.actualizarCobertura(ubicacionId, coberturaId, c => {
      const garantias = [...c.garantias];
      const idx = garantias.indexOf(garantiaId);
      if (idx >= 0) garantias.splice(idx, 1);
      else garantias.push(garantiaId);
      return { ...c, garantias };
    });
  }

  emitirGuardar(ubicacionId: string): void {
    this.guardar.emit({
      ubicacionId,
      coberturas: this.getCoberturasUbicacion(ubicacionId),
      version: this.version()
    });
  }

  private getCoberturasUbicacion(ubicacionId: string): Cobertura[] {
    return this.coberturasState().get(ubicacionId) ?? [];
  }

  private getCobertura(ubicacionId: string, coberturaId: string): Cobertura | undefined {
    return this.getCoberturasUbicacion(ubicacionId).find(c => c.coberturaId === coberturaId);
  }

  private actualizarUbicacion(ubicacionId: string, coberturas: Cobertura[]): void {
    this.coberturasState.update(map => {
      const next = new Map(map);
      next.set(ubicacionId, coberturas);
      return next;
    });
  }

  private actualizarCobertura(
    ubicacionId: string,
    coberturaId: string,
    fn: (c: Cobertura) => Cobertura
  ): void {
    const coberturas = this.getCoberturasUbicacion(ubicacionId).map(c =>
      c.coberturaId === coberturaId ? fn(c) : c
    );
    this.actualizarUbicacion(ubicacionId, coberturas);
  }
}

import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Ubicacion } from '../../../domain/quotes/model/ubicacion.model';
import { UbicacionChipComponent } from './ubicacion-chip.component';

@Component({
  selector: 'app-ubicaciones-grid',
  standalone: true,
  imports: [UbicacionChipComponent],
  template: `
    <div class="grid-wrapper">
      @if (loading) {
        <div class="grid-loading">Cargando ubicaciones...</div>
      } @else if (ubicaciones.length === 0) {
        <div class="grid-empty">No hay ubicaciones agregadas aún.</div>
      } @else {
        <table class="grid-table">
          <thead>
            <tr>
              <th>Ubicación</th>
              <th>Código Postal</th>
              <th>Zona</th>
              <th>Giro</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (u of ubicaciones; track u.ubicacionId) {
              <tr>
                <td>{{ u.descripcionUbicacion }}</td>
                <td>{{ u.codigoPostal }}</td>
                <td>{{ u.zona?.tipo ?? '-' }} / {{ u.zona?.nivel ?? '-' }}</td>
                <td>{{ u.giro.nombre }}</td>
                <td><app-ubicacion-chip [ubicacion]="u" /></td>
                <td class="actions-cell">
                  <button class="btn-action btn-edit" (click)="edit.emit(u)">Editar</button>
                  <button class="btn-action btn-delete" (click)="delete.emit(u)">Eliminar</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
  styles: [`
    .grid-table { width:100%; border-collapse:collapse; }
    .grid-table th, .grid-table td { padding:10px 12px; border-bottom:1px solid #e0e0e0; text-align:left; font-size:14px; }
    .grid-table th { background:#f5f5f5; font-weight:600; }
    .grid-loading, .grid-empty { padding:20px; text-align:center; color:#888; }
    .actions-cell { display:flex; gap:8px; }
    .btn-action { padding:4px 10px; border:none; border-radius:4px; cursor:pointer; font-size:13px; }
    .btn-edit { background:#0071bc; color:#fff; }
    .btn-delete { background:#c62828; color:#fff; }
  `]
})
export class UbicacionesGridComponent {
  @Input({ required: true }) ubicaciones: Ubicacion[] = [];
  @Input() loading = false;
  @Output() edit = new EventEmitter<Ubicacion>();
  @Output() delete = new EventEmitter<Ubicacion>();
}

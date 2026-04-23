import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CodigoPostalDirective } from '../../../core/directives/codigo-postal.directive';
import { Ubicacion, AgregarUbicacionCommand, ActualizarUbicacionCommand } from '../../../domain/quotes/model/ubicacion.model';

@Component({
  selector: 'app-ubicacion-editor',
  standalone: true,
  imports: [FormsModule, CodigoPostalDirective],
  template: `
    @if (isOpen) {
      <div class="modal-overlay">
        <div class="modal-box">
          <h2>{{ ubicacion ? 'Editar Ubicación' : 'Nueva Ubicación' }}</h2>

          @if (errorMessage) {
            <div class="form-error-banner">{{ errorMessage }}</div>
          }

          <form (ngSubmit)="onSubmit()">
            <div class="form-group">
              <label>Descripción *</label>
              <input [(ngModel)]="form.descripcionUbicacion" name="descripcion"
                     maxlength="255" required placeholder="Ej. Local principal centro" />
            </div>
            <div class="form-group">
              <label>Código Postal * (6 dígitos)</label>
              <input [(ngModel)]="form.codigoPostal" name="codigoPostal"
                     appCodigoPostal required placeholder="110111" />
            </div>
            <div class="form-group">
              <label>Nombre del Giro *</label>
              <input [(ngModel)]="form.giroNombre" name="giroNombre" required placeholder="Ej. Restaurante" />
            </div>
            <div class="form-group">
              <label>Clave de Incendio *</label>
              <input [(ngModel)]="form.giroClave" name="giroClave" required placeholder="Ej. REST01" />
              @if (claveIncendioVacia) {
                <span class="field-error">Clave de incendio es requerida</span>
              }
            </div>
            <div class="modal-actions">
              <button type="button" class="btn btn-secondary" (click)="cancelled.emit()">Cancelar</button>
              <button type="submit" class="btn btn-primary" [disabled]="loading">
                {{ loading ? 'Guardando...' : 'Guardar' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    }
  `,
  styles: [`
    .modal-overlay { position:fixed; inset:0; background:rgba(0,0,0,0.4); display:flex; align-items:center; justify-content:center; z-index:1000; }
    .modal-box { background:#fff; padding:24px; border-radius:8px; width:480px; max-width:95vw; }
    .form-group { margin-bottom:16px; }
    label { display:block; font-weight:600; margin-bottom:4px; font-size:14px; }
    input { width:100%; padding:8px 10px; border:1px solid #ccc; border-radius:4px; font-size:14px; box-sizing:border-box; }
    .modal-actions { display:flex; gap:10px; justify-content:flex-end; margin-top:20px; }
    .btn { padding:8px 18px; border:none; border-radius:4px; cursor:pointer; font-size:14px; }
    .btn-primary { background:#0071bc; color:#fff; }
    .btn-secondary { background:#e0e0e0; color:#333; }
    .btn:disabled { opacity:0.6; cursor:not-allowed; }
    .form-error-banner { background:#fdecea; color:#c62828; padding:10px; border-radius:4px; margin-bottom:12px; font-size:14px; }
    .field-error { color:#c62828; font-size:12px; margin-top:2px; display:block; }
  `]
})
export class UbicacionEditorComponent implements OnChanges {
  @Input() isOpen = false;
  @Input() ubicacion: Ubicacion | null = null;
  @Input() loading = false;
  @Input() errorMessage: string | null = null;
  @Output() saved = new EventEmitter<AgregarUbicacionCommand | ActualizarUbicacionCommand>();
  @Output() cancelled = new EventEmitter<void>();

  form = { descripcionUbicacion: '', codigoPostal: '', giroNombre: '', giroClave: '' };
  claveIncendioVacia = false;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['ubicacion'] || changes['isOpen']) {
      if (this.ubicacion) {
        this.form = {
          descripcionUbicacion: this.ubicacion.descripcionUbicacion,
          codigoPostal: this.ubicacion.codigoPostal,
          giroNombre: this.ubicacion.giro?.nombre ?? '',
          giroClave: this.ubicacion.giro?.claveIncendio ?? ''
        };
      } else {
        this.form = { descripcionUbicacion: '', codigoPostal: '', giroNombre: '', giroClave: '' };
      }
      this.claveIncendioVacia = false;
    }
  }

  onSubmit(): void {
    if (!this.form.giroClave.trim()) {
      this.claveIncendioVacia = true;
      return;
    }
    this.claveIncendioVacia = false;
    this.saved.emit({ ...this.form });
  }
}

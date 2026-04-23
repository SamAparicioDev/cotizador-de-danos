import { Component, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Modal de conflicto de versión (409 optimistic locking).
 * Dumb component: solo inputs/outputs, sin lógica de negocio.
 * CRITERIO-5.2
 */
@Component({
  selector: 'app-conflicto-version-modal',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (isOpen()) {
      <div class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="conflicto-title">
        <div class="modal-content">
          <h2 id="conflicto-title">Conflicto de versión</h2>
          <p>La cotización fue modificada por otro usuario. Por favor, recargue para obtener la versión actual.</p>
          <p class="version-info">Versión del servidor: <strong>{{ serverVersion() }}</strong></p>
          <div class="modal-actions">
            <button
              class="btn-primary"
              (click)="recargar.emit()"
              data-testid="btn-recargar">
              Recargar versión actual
            </button>
            <button
              class="btn-secondary"
              (click)="descartar.emit()"
              data-testid="btn-descartar">
              Descartar cambios
            </button>
          </div>
        </div>
      </div>
    }
  `,
  styles: [`
    .modal-overlay {
      position: fixed;
      inset: 0;
      background: rgba(0,0,0,0.5);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1000;
    }
    .modal-content {
      background: white;
      padding: 2rem;
      border-radius: 8px;
      max-width: 480px;
      width: 90%;
    }
    .modal-actions {
      display: flex;
      gap: 1rem;
      margin-top: 1.5rem;
      justify-content: flex-end;
    }
    .version-info { color: #666; font-size: 0.875rem; }
  `]
})
export class ConflictoVersionModalComponent {
  readonly isOpen = input<boolean>(false);
  readonly serverVersion = input<number>(0);

  readonly recargar = output<void>();
  readonly descartar = output<void>();
}

import { Component, OnInit, inject, signal, computed, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CoberturasUseCase } from '../../../application/quotes/coberturas.usecase';
import { GestionarUbicacionesUseCase } from '../../../application/quotes/gestionar-ubicaciones.usecase';
import { CoberturasTablaComponent, GuardarCoberturasEvent } from '../components/coberturas-tabla.component';
import { ConflictoVersionModalComponent } from '../components/conflicto-version-modal.component';
import { CoberturaDefinicion, Cobertura, CoberturaPorUbicacion } from '../../../domain/quotes/model/cobertura.model';
import { Ubicacion } from '../../../domain/quotes/model/ubicacion.model';

/**
 * Página principal de Información Técnica y Coberturas.
 * Smart component: orquesta carga de catálogo, ubicaciones y guardado.
 * Ruta: /quotes/:folio/technical-info
 * CRITERIO-1.1, 1.2, 5.1, 5.2, 5.3
 */
@Component({
  selector: 'app-technical-info-page',
  standalone: true,
  imports: [
    CommonModule,
    CoberturasTablaComponent,
    ConflictoVersionModalComponent
  ],
  template: `
    <div class="technical-info-page">
      <h1>Información Técnica y Coberturas</h1>
      <p class="folio-label">Folio: <strong>{{ folio() }}</strong></p>

      @if (loadingCatalogo()) {
        <div class="spinner" role="status">Cargando catálogo de coberturas...</div>
      }

      @if (errorCatalogo()) {
        <div class="error-banner" role="alert">
          <span>{{ errorCatalogo() }}</span>
          <button (click)="recargarCatalogo()" data-testid="btn-reintentar">Reintentar</button>
        </div>
      }

      @if (!loadingCatalogo() && !errorCatalogo()) {
        <app-coberturas-tabla
          [ubicaciones]="ubicaciones()"
          [catalogo]="catalogoCoberturas()"
          [loading]="guardandoCoberturas()"
          [version]="versionActual()"
          (guardar)="guardarCoberturasUbicacion($event)"
        />
      }

      <app-conflicto-version-modal
        [isOpen]="conflictoVersion()"
        [serverVersion]="serverVersionConflicto()"
        (recargar)="resolverConflictoRecarga()"
        (descartar)="resolverConflictoDescarte()"
      />

      <div class="page-actions">
        <button class="btn-secondary" (click)="irAtras()" data-testid="btn-atras">
          Atras
        </button>
        <button
          class="btn-primary"
          [disabled]="!puedeAvanzar()"
          (click)="irProximo()"
          data-testid="btn-siguiente"
          [title]="!puedeAvanzar() ? 'Cada ubicacion debe tener al menos la cobertura de Incendio' : ''">
          Siguiente
        </button>
      </div>
    </div>
  `,
  styles: [`
    .technical-info-page { padding: 2rem; max-width: 1200px; margin: 0 auto; }
    .folio-label { color: #666; margin-bottom: 1.5rem; }
    .spinner { padding: 1rem; color: #1976d2; }
    .error-banner { padding: 1rem; background: #ffebee; border: 1px solid #ef9a9a; border-radius: 4px; margin-bottom: 1rem; display: flex; align-items: center; gap: 1rem; }
    .page-actions { display: flex; gap: 1rem; margin-top: 2rem; justify-content: flex-end; }
    .btn-primary { padding: 10px 24px; background: #1976d2; color: white; border: none; border-radius: 4px; cursor: pointer; }
    .btn-primary:disabled { opacity: 0.5; cursor: not-allowed; }
    .btn-secondary { padding: 10px 24px; background: white; color: #1976d2; border: 1px solid #1976d2; border-radius: 4px; cursor: pointer; }
  `]
})
export class TechnicalInfoPageComponent implements OnInit {
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private coberturasUseCase = inject(CoberturasUseCase);
  private ubicacionesUseCase = inject(GestionarUbicacionesUseCase);
  private destroyRef = inject(DestroyRef);

  readonly folio = signal<string>('');
  readonly ubicaciones = signal<Ubicacion[]>([]);
  readonly catalogoCoberturas = signal<CoberturaDefinicion[]>([]);
  readonly coberturasGuardadas = signal<CoberturaPorUbicacion[]>([]);
  readonly versionActual = signal<number>(1);

  readonly loadingCatalogo = signal(false);
  readonly errorCatalogo = signal<string | null>(null);
  readonly guardandoCoberturas = signal(false);
  readonly conflictoVersion = signal(false);
  readonly serverVersionConflicto = signal(0);

  /**
   * CRITERIO-5.3: Solo permite avanzar si todas las ubicaciones tienen cobertura Incendio guardada.
   */
  readonly puedeAvanzar = computed(() => {
    const ubicaciones = this.ubicaciones();
    if (ubicaciones.length === 0) return false;

    return ubicaciones.every(u => {
      const coberturas = this.coberturasGuardadas();
      const cobPorUbic = coberturas.find(c => c.ubicacionId === u.ubicacionId);
      return cobPorUbic?.coberturas.some(c => c.coberturaId === 'cob-incendio' && c.sumaAsegurada > 0) ?? false;
    });
  });

  ngOnInit(): void {
    this.folio.set(this.route.snapshot.paramMap.get('folio') ?? '');
    this.cargarUbicacionesYCatalogo();
  }

  cargarUbicacionesYCatalogo(): void {
    // Cargar ubicaciones con versión
    this.ubicacionesUseCase.listarConVersion(this.folio())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ ubicaciones, version }) => {
          this.ubicaciones.set(ubicaciones);
          this.versionActual.set(version);
        },
        error: () => {}
      });

    // Cargar catálogo
    this.loadingCatalogo.set(true);
    this.errorCatalogo.set(null);
    this.coberturasUseCase.obtenerCatalogo(this.folio())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (catalogo) => {
          this.catalogoCoberturas.set(catalogo);
          this.loadingCatalogo.set(false);
        },
        error: () => {
          this.errorCatalogo.set('Error al cargar el catálogo de coberturas. Intente nuevamente.');
          this.loadingCatalogo.set(false);
        }
      });
  }

  guardarCoberturasUbicacion(event: GuardarCoberturasEvent): void {
    this.guardandoCoberturas.set(true);

    this.coberturasUseCase
      .guardar(this.folio(), event.ubicacionId, event.coberturas, event.version)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (cotizacion) => {
          this.versionActual.set(cotizacion.version);
          this.coberturasGuardadas.set(cotizacion.coberturasPorlubicacion ?? []);
          this.guardandoCoberturas.set(false);
          // Toast de exito (puede ser via servicio de notificaciones)
          console.info('Coberturas guardadas para ubicacion:', event.ubicacionId);
        },
        error: (err) => {
          this.guardandoCoberturas.set(false);
          this.manejarErrorGuardar(err);
        }
      });
  }

  private manejarErrorGuardar(err: any): void {
    if (err?.type === 'CONFLICT' || err?.status === 409) {
      this.serverVersionConflicto.set(err?.serverVersion ?? err?.versionActual ?? 0);
      this.conflictoVersion.set(true);
    }
    // Otros errores: se podrían manejar con un servicio de notificaciones
  }

  resolverConflictoRecarga(): void {
    this.conflictoVersion.set(false);
    this.cargarUbicacionesYCatalogo();
  }

  resolverConflictoDescarte(): void {
    this.conflictoVersion.set(false);
  }

  recargarCatalogo(): void {
    this.cargarUbicacionesYCatalogo();
  }

  irAtras(): void {
    this.router.navigate(['/quotes', this.folio(), 'locations']);
  }

  irProximo(): void {
    this.router.navigate(['/quotes', this.folio(), 'calculation']);
  }
}

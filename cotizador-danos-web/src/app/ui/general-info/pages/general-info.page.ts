import { Component, OnInit, inject, signal, DestroyRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { ShellComponent } from '../../../shared/ui/shell/shell.component';
import { CotizacionModel, EstadoCotizacion } from '../../../domain/cotizacion/cotizacion.model';
import { AgentModel, DatosGeneralesRequest } from '../../../domain/general-info/model/datos-generales.model';
import { GuardarDatosGeneralesUseCase } from '../../../application/general-info/guardar-datos-generales.usecase';
import { ObtenerCotizacionUseCase } from '../../../application/cotizacion/obtener-cotizacion.usecase';
import { ListarAgentesUseCase } from '../../../application/agentes/listar-agentes.usecase';
import { DatosGeneralesFormComponent } from '../components/datos-generales-form.component';
import { ConflictModalComponent } from '../components/conflict-modal.component';

@Component({
  selector: 'app-general-info-page',
  standalone: true,
  imports: [
    ShellComponent,
    DatosGeneralesFormComponent,
    ConflictModalComponent,
  ],
  templateUrl: './general-info.page.html',
  styleUrl: './general-info.page.css',
})
export class GeneralInfoPage implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private guardarUseCase = inject(GuardarDatosGeneralesUseCase);
  private obtenerUseCase = inject(ObtenerCotizacionUseCase);
  private listarAgentesUseCase = inject(ListarAgentesUseCase);
  private destroyRef = inject(DestroyRef);

  readonly folio = signal('');
  readonly cotizacion = signal<CotizacionModel | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly saving = signal(false);
  readonly showConflictModal = signal(false);
  readonly agentes = signal<AgentModel[]>([]);
  readonly agentesLoading = signal(false);
  readonly agentesError = signal('');

  ngOnInit(): void {
    const folioParam = this.route.snapshot.paramMap.get('folio') ?? '';
    this.folio.set(folioParam);
    this.loadAgentes();
  }

  loadAgentes(): void {
    this.agentesLoading.set(true);
    this.agentesError.set('');

    this.listarAgentesUseCase
      .execute()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (agents) => {
          this.agentes.set(agents);
          this.agentesLoading.set(false);
        },
        error: () => {
          this.agentesError.set('No se pudo cargar la lista de agentes.');
          this.agentesLoading.set(false);
        },
      });
  }

  onSave(datos: DatosGeneralesRequest): void {
    this.saving.set(true);
    this.error.set(null);

    this.guardarUseCase
      .execute(this.folio(), datos)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/quotes', this.folio(), 'locations']);
        },
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          if (err.status === 409) {
            this.showConflictModal.set(true);
          } else {
            this.error.set('No se pudo guardar los datos generales. Intenta de nuevo.');
          }
        },
      });
  }

  onReloadConflict(): void {
    this.showConflictModal.set(false);
    this.loading.set(true);
    this.error.set(null);

    this.obtenerUseCase
      .execute(this.folio())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (cot) => {
          this.cotizacion.set(cot);
          this.loading.set(false);
        },
        error: () => {
          this.error.set('No se pudo recargar la cotizacion. Intenta de nuevo.');
          this.loading.set(false);
        },
      });
  }

  onCancelConflict(): void {
    this.showConflictModal.set(false);
  }

  badgeClass(estado: EstadoCotizacion | string): string {
    const map: Record<string, string> = {
      BORRADOR: 'badge--neutral',
      EN_PROCESO: 'badge--warning',
      CALCULADA: 'badge--success',
    };
    return map[estado] ?? 'badge--neutral';
  }
}

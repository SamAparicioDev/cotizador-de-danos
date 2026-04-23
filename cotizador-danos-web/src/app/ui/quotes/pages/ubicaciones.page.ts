import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { GestionarUbicacionesUseCase } from '../../../application/quotes/gestionar-ubicaciones.usecase';
import { Ubicacion, AgregarUbicacionCommand, ActualizarUbicacionCommand } from '../../../domain/quotes/model/ubicacion.model';
import { UbicacionesGridComponent } from '../components/ubicaciones-grid.component';
import { UbicacionEditorComponent } from '../components/ubicacion-editor.component';
import { UbicacionAlertasComponent } from '../components/ubicacion-alertas.component';

@Component({
  selector: 'app-ubicaciones-page',
  standalone: true,
  imports: [UbicacionesGridComponent, UbicacionEditorComponent, UbicacionAlertasComponent],
  template: `
    <div class="ubicaciones-page">
      <h1 class="page-title">Ubicaciones Asegurables</h1>

      <app-ubicacion-alertas [ubicaciones]="ubicaciones()" />

      <div class="page-actions">
        <button class="btn btn-primary" (click)="abrirEditor()">+ Agregar Ubicación</button>
      </div>

      <app-ubicaciones-grid
        [ubicaciones]="ubicaciones()"
        [loading]="loading()"
        (edit)="editarUbicacion($event)"
        (delete)="confirmarEliminar($event)" />

      <app-ubicacion-editor
        [isOpen]="isEditorOpen()"
        [ubicacion]="ubicacionEnEdicion()"
        [loading]="guardando()"
        [errorMessage]="editorError()"
        (saved)="onGuardado($event)"
        (cancelled)="cerrarEditor()" />

      <div class="calcular-section">
        <button
          class="btn btn-siguiente"
          [disabled]="!tieneUbicacionCompleta()"
          [title]="!tieneUbicacionCompleta() ? 'Completa al menos una ubicación para continuar' : ''"
          (click)="irSiguiente()"
          data-testid="btn-siguiente">
          Siguiente
        </button>
        <button
          class="btn btn-calcular"
          [disabled]="!tieneUbicacionCompleta()"
          [title]="!tieneUbicacionCompleta() ? 'Completa al menos una ubicación para calcular' : ''"
          (click)="irCalcular()"
          data-testid="btn-calcular">
          Calcular Prima
        </button>
      </div>
    </div>
  `,
  styles: [`
    .ubicaciones-page { padding:24px; max-width:900px; margin:0 auto; }
    .page-title { font-size:22px; font-weight:700; margin-bottom:16px; }
    .page-actions { margin-bottom:16px; }
    .btn { padding:10px 20px; border:none; border-radius:4px; cursor:pointer; font-size:14px; }
    .btn-primary { background:#0071bc; color:#fff; }
    .btn-calcular { background:#2e7d32; color:#fff; padding:12px 28px; font-size:15px; margin-top:24px; }
    .btn-siguiente { background:#1976d2; color:#fff; padding:12px 28px; font-size:15px; margin-top:24px; margin-right: 8px; }
    .btn:disabled { opacity:0.5; cursor:not-allowed; }
    .calcular-section { text-align:right; margin-top:16px; }
  `]
})
export class UbicacionesPageComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private useCase = inject(GestionarUbicacionesUseCase);
  private destroyRef = inject(DestroyRef);

  folio = signal('');
  ubicaciones = signal<Ubicacion[]>([]);
  cotizacionVersion = signal<number>(1);
  loading = signal(false);
  guardando = signal(false);
  isEditorOpen = signal(false);
  ubicacionEnEdicion = signal<Ubicacion | null>(null);
  editorError = signal<string | null>(null);

  tieneUbicacionCompleta = computed(() =>
    this.ubicaciones().some(u => u.estadoUbicacion === 'COMPLETA')
  );

  ngOnInit(): void {
    this.folio.set(this.route.snapshot.paramMap.get('folio') ?? '');
    this.cargarUbicaciones();
  }

  cargarUbicaciones(): void {
    this.loading.set(true);
    this.useCase.listarConVersion(this.folio()).subscribe({
      next: (result) => {
        this.ubicaciones.set(result.ubicaciones);
        this.cotizacionVersion.set(result.version);
        this.loading.set(false);
      },
      error: (err) => { console.error(err); this.loading.set(false); }
    });
  }

  abrirEditor(): void {
    this.ubicacionEnEdicion.set(null);
    this.editorError.set(null);
    this.isEditorOpen.set(true);
  }

  editarUbicacion(u: Ubicacion): void {
    this.ubicacionEnEdicion.set(u);
    this.editorError.set(null);
    this.isEditorOpen.set(true);
  }

  cerrarEditor(): void {
    this.isEditorOpen.set(false);
    this.ubicacionEnEdicion.set(null);
    this.editorError.set(null);
  }

  onGuardado(cmd: AgregarUbicacionCommand | ActualizarUbicacionCommand): void {
    this.guardando.set(true);
    this.editorError.set(null);
    const enEdicion = this.ubicacionEnEdicion();

    if (enEdicion) {
      const updateCmd: ActualizarUbicacionCommand = {
        ...(cmd as Omit<ActualizarUbicacionCommand, 'version'>),
        version: this.cotizacionVersion()
      };
      this.useCase.actualizar(this.folio(), enEdicion.ubicacionId, updateCmd).subscribe({
        next: (list) => { this.ubicaciones.set(list); this.guardando.set(false); this.cerrarEditor(); },
        error: (err) => { this.editorError.set(err?.message ?? 'Error al actualizar'); this.guardando.set(false); }
      });
    } else {
      this.useCase.agregar(this.folio(), cmd as AgregarUbicacionCommand).subscribe({
        next: (list) => { this.ubicaciones.set(list); this.guardando.set(false); this.cerrarEditor(); },
        error: (err) => { this.editorError.set(err?.detail ?? err?.message ?? 'Error al guardar'); this.guardando.set(false); }
      });
    }
  }

  confirmarEliminar(u: Ubicacion): void {
    if (confirm(`¿Eliminar la ubicación "${u.descripcionUbicacion}"?`)) {
      this.useCase.eliminar(this.folio(), u.ubicacionId).subscribe({
        next: () => this.cargarUbicaciones(),
        error: (err) => alert(err?.detail ?? 'No se pudo eliminar la ubicación')
      });
    }
  }

  irCalcular(): void {
    this.router.navigate(['/quotes', this.folio(), 'calculation']);
  }

  irSiguiente(): void {
    this.router.navigate(['/quotes', this.folio(), 'technical-info']);
  }
}

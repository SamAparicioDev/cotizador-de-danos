import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { ShellComponent } from '../../../shared/ui/shell/shell.component';
import { ButtonComponent } from '../../../shared/ui/button/button.component';
import { CotizacionModel, EstadoCotizacion } from '../../../domain/cotizacion/cotizacion.model';
import { CrearCotizacionUseCase } from '../../../application/cotizacion/crear-cotizacion.usecase';
import { ListarCotizacionesUseCase } from '../../../application/cotizacion/listar-cotizaciones.usecase';

@Component({
  selector: 'app-cotizador-page',
  standalone: true,
  imports: [ShellComponent, ButtonComponent, DatePipe],
  templateUrl: './cotizador.page.html',
})
export class CotizadorPage implements OnInit {
  private router = inject(Router);
  private crearUseCase = inject(CrearCotizacionUseCase);
  private listarUseCase = inject(ListarCotizacionesUseCase);

  readonly cotizaciones = signal<CotizacionModel[]>([]);
  readonly listLoading = signal(false);   // carga de la lista
  readonly creating = signal(false);      // creación de nueva cotización
  readonly error = signal<string | null>(null);
  readonly query = signal('');
  readonly page = signal(0);
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);

  private searchSubject = new Subject<string>();

  ngOnInit(): void {
    this.searchSubject
      .pipe(debounceTime(300), distinctUntilChanged())
      .subscribe((q) => {
        this.query.set(q);
        this.page.set(0);
        this.cargarCotizaciones();
      });

    this.cargarCotizaciones();
  }

  private cargarCotizaciones(): void {
    this.listLoading.set(true);
    this.error.set(null);

    this.listarUseCase
      .execute(this.query() || undefined, this.page())
      .subscribe({
        next: (result) => {
          this.cotizaciones.set(result.content);
          this.totalPages.set(result.totalPages);
          this.totalElements.set(result.totalElements);
          this.listLoading.set(false);
        },
        error: () => {
          this.error.set('No se pudo cargar la lista de cotizaciones. Intenta de nuevo.');
          this.listLoading.set(false);
        },
      });
  }

  onBuscar(q: string): void {
    this.searchSubject.next(q);
  }

  onNuevaCotizacion(): void {
    this.creating.set(true);
    this.error.set(null);
    this.crearUseCase.execute().subscribe({
      next: (cotizacion) => {
        this.creating.set(false);
        this.router.navigate(['/quotes', cotizacion.numeroFolio, 'general-info']);
      },
      error: () => {
        this.error.set('No se pudo crear la cotización. Intenta de nuevo.');
        this.creating.set(false);
      },
    });
  }

  onPageChange(p: number): void {
    this.page.set(p);
    this.cargarCotizaciones();
  }

  onVerCotizacion(folio: string): void {
    this.router.navigate(['/quotes', folio, 'general-info']);
  }

  badgeClass(estado: EstadoCotizacion): string {
    const map: Record<EstadoCotizacion, string> = {
      BORRADOR: 'badge--neutral',
      EN_PROCESO: 'badge--warning',
      CALCULADA: 'badge--success',
    };
    return map[estado];
  }
}

import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CoberturasHttpRepository } from '../../infrastructure/quotes/http/coberturas-http.repository';
import { Cobertura, CoberturaDefinicion, Cotizacion } from '../../domain/quotes/model/cobertura.model';

/**
 * Use Case de aplicación para coberturas y garantías.
 * Orquesta la comunicación entre la UI y el repositorio HTTP.
 * SPEC-005: HU-01, HU-02, HU-05
 */
@Injectable({ providedIn: 'root' })
export class CoberturasUseCase {
  private repo = inject(CoberturasHttpRepository);

  /**
   * CRITERIO-1.1: Carga el catálogo de coberturas desde plataforma-danos-back.
   */
  obtenerCatalogo(folio: string): Observable<CoberturaDefinicion[]> {
    return this.repo.obtenerCatalogo(folio);
  }

  /**
   * CRITERIO-5.1: Guarda las coberturas para una ubicación con control de versión.
   */
  guardar(
    folio: string,
    ubicacionId: string,
    coberturas: Cobertura[],
    version: number
  ): Observable<Cotizacion> {
    return this.repo.guardar(folio, ubicacionId, { coberturas, version });
  }
}

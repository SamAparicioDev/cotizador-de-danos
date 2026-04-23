import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CotizacionModel, PagedResult } from '../../domain/cotizacion/cotizacion.model';
import { CotizacionHttpRepository } from '../../infrastructure/cotizacion/cotizacion-http.repository';

@Injectable({ providedIn: 'root' })
export class ListarCotizacionesUseCase {
  private repo = inject(CotizacionHttpRepository);

  execute(q?: string, page = 0, size = 20): Observable<PagedResult<CotizacionModel>> {
    return this.repo.listar(q, page, size);
  }
}

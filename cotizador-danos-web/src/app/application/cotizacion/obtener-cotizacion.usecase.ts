import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CotizacionHttpRepository } from '../../infrastructure/cotizacion/cotizacion-http.repository';
import { CotizacionModel } from '../../domain/cotizacion/cotizacion.model';

@Injectable({ providedIn: 'root' })
export class ObtenerCotizacionUseCase {
  private repo = inject(CotizacionHttpRepository);

  execute(folio: string): Observable<CotizacionModel> {
    return this.repo.obtener(folio);
  }
}

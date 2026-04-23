import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CotizacionModel } from '../../domain/cotizacion/cotizacion.model';
import { CotizacionHttpRepository } from '../../infrastructure/cotizacion/cotizacion-http.repository';

@Injectable({ providedIn: 'root' })
export class CrearCotizacionUseCase {
  private repo = inject(CotizacionHttpRepository);

  execute(): Observable<CotizacionModel> {
    return this.repo.crear();
  }
}

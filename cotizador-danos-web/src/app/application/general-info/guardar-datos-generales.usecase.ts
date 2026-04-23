import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CotizacionHttpRepository } from '../../infrastructure/cotizacion/cotizacion-http.repository';
import { DatosGeneralesRequest, DatosGeneralesResponse } from '../../domain/general-info/model/datos-generales.model';

@Injectable({ providedIn: 'root' })
export class GuardarDatosGeneralesUseCase {
  private repo = inject(CotizacionHttpRepository);

  execute(folio: string, datos: DatosGeneralesRequest): Observable<DatosGeneralesResponse> {
    return this.repo.guardarDatosGenerales(folio, datos);
  }
}

import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CotizacionModel, PagedResult } from '../../domain/cotizacion/cotizacion.model';
import { DatosGeneralesRequest, DatosGeneralesResponse } from '../../domain/general-info/model/datos-generales.model';

@Injectable({ providedIn: 'root' })
export class CotizacionHttpRepository {
  private http = inject(HttpClient);

  crear(): Observable<CotizacionModel> {
    return this.http.post<CotizacionModel>('/api/v1/cotizaciones', {}, {
      headers: { 'Idempotency-Key': crypto.randomUUID() }
    });
  }

  listar(q?: string, page = 0, size = 20): Observable<PagedResult<CotizacionModel>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (q) params = params.set('q', q);
    return this.http.get<PagedResult<CotizacionModel>>('/api/v1/cotizaciones', { params });
  }

  guardarDatosGenerales(folio: string, datos: DatosGeneralesRequest): Observable<DatosGeneralesResponse> {
    return this.http.patch<DatosGeneralesResponse>(`/api/v1/cotizaciones/${folio}/datos-generales`, datos);
  }

  obtener(folio: string): Observable<CotizacionModel> {
    return this.http.get<CotizacionModel>(`/api/v1/cotizaciones/${folio}`);
  }
}

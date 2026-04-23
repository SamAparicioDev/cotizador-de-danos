import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Observable, catchError, map, throwError } from 'rxjs';
import { Ubicacion, AgregarUbicacionCommand, ActualizarUbicacionCommand } from '../../../domain/quotes/model/ubicacion.model';

interface CotizacionConUbicacionesResponse {
  numeroFolio: string;
  estadoCotizacion: string;
  version: number;
  ubicaciones: Ubicacion[];
}

@Injectable({ providedIn: 'root' })
export class UbicacionHttpRepository {
  private http = inject(HttpClient);
  private baseUrl = `/api/v1/cotizaciones`;

  agregar(folio: string, command: AgregarUbicacionCommand): Observable<Ubicacion[]> {
    return this.http.post<CotizacionConUbicacionesResponse>(
      `${this.baseUrl}/${folio}/ubicaciones`, command
    ).pipe(
      map(res => res.ubicaciones ?? []),
      catchError(this.handleError)
    );
  }

  actualizar(folio: string, ubicacionId: string, command: ActualizarUbicacionCommand): Observable<Ubicacion[]> {
    return this.http.patch<CotizacionConUbicacionesResponse>(
      `${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`, command
    ).pipe(
      map(res => res.ubicaciones ?? []),
      catchError((err: HttpErrorResponse) => {
        if (err.status === 409) {
          return throwError(() => ({ type: 'CONFLICT', message: err.error?.detail ?? 'Conflicto de version' }));
        }
        return this.handleError(err);
      })
    );
  }

  eliminar(folio: string, ubicacionId: string, version?: number): Observable<void> {
    let params = new HttpParams();
    if (version !== undefined) {
      params = params.set('version', version.toString());
    }
    return this.http.delete(
      `${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`, { params, responseType: 'text' }
    ).pipe(
      map(() => void 0),
      catchError(this.handleError)
    );
  }

  listar(folio: string): Observable<{ ubicaciones: Ubicacion[]; version: number }> {
    return this.http.get<CotizacionConUbicacionesResponse>(
      `${this.baseUrl}/${folio}/ubicaciones`
    ).pipe(
      map(res => ({ ubicaciones: res.ubicaciones ?? [], version: res.version ?? 1 })),
      catchError(this.handleError)
    );
  }

  private handleError(err: HttpErrorResponse): Observable<never> {
    return throwError(() => err.error ?? err);
  }
}

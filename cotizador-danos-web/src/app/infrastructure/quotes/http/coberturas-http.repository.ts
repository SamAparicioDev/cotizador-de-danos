import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { CoberturaDefinicion, Cotizacion, GuardarCoberturasPayload } from '../../../domain/quotes/model/cobertura.model';

/**
 * HTTP Repository de infraestructura para coberturas.
 * Implementa calls HTTP a plataforma-danos-back.
 * Captura 409 y propaga con información de versión del servidor.
 */
@Injectable({ providedIn: 'root' })
export class CoberturasHttpRepository {
  private http = inject(HttpClient);
  private baseUrl = `/api/v1/cotizaciones`;

  obtenerCatalogo(folio: string): Observable<CoberturaDefinicion[]> {
    return this.http.get<CoberturaDefinicion[]>(
      `${this.baseUrl}/${folio}/coberturas-catalogo`
    ).pipe(
      catchError(this.handleError)
    );
  }

  guardar(
    folio: string,
    ubicacionId: string,
    payload: GuardarCoberturasPayload
  ): Observable<Cotizacion> {
    return this.http.patch<Cotizacion>(
      `${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}/coberturas`,
      payload
    ).pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 409) {
          // Preservar la versión del servidor si viene en el body
          const enrichedError = {
            ...err.error,
            status: 409,
            serverVersion: err.error?.versionActual ?? (payload.version + 1)
          };
          return throwError(() => ({ type: 'CONFLICT', ...enrichedError }));
        }
        return this.handleError(err);
      })
    );
  }

  private handleError(err: HttpErrorResponse): Observable<never> {
    return throwError(() => err.error ?? err);
  }
}

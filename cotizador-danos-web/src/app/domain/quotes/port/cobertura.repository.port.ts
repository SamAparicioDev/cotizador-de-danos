import { Observable } from 'rxjs';
import { CoberturaDefinicion, Cotizacion, GuardarCoberturasPayload } from '../model/cobertura.model';

/**
 * Output Port del dominio para el repositorio de coberturas.
 * La implementación concreta está en CoberturasHttpRepository (infraestructura).
 */
export interface CoberturaRepositoryPort {
  obtenerCatalogo(folio: string): Observable<CoberturaDefinicion[]>;
  guardar(folio: string, ubicacionId: string, payload: GuardarCoberturasPayload): Observable<Cotizacion>;
}

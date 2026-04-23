import { Observable } from 'rxjs';
import { DatosGeneralesRequest, DatosGeneralesResponse } from '../model/datos-generales.model';

export interface DatosGeneralesRepositoryPort {
  guardar(folio: string, datos: DatosGeneralesRequest): Observable<DatosGeneralesResponse>;
  obtener(folio: string): Observable<DatosGeneralesResponse>;
}

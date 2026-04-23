import { Observable } from 'rxjs';
import { Ubicacion, AgregarUbicacionCommand, ActualizarUbicacionCommand } from '../model/ubicacion.model';

export interface UbicacionRepositoryPort {
  agregar(folio: string, command: AgregarUbicacionCommand): Observable<Ubicacion[]>;
  actualizar(folio: string, ubicacionId: string, command: ActualizarUbicacionCommand): Observable<Ubicacion[]>;
  eliminar(folio: string, ubicacionId: string, version?: number): Observable<void>;
  listar(folio: string): Observable<{ ubicaciones: Ubicacion[]; version: number }>;
}

import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { UbicacionHttpRepository } from '../../infrastructure/quotes/http/ubicacion-http.repository';
import { Ubicacion, AgregarUbicacionCommand, ActualizarUbicacionCommand } from '../../domain/quotes/model/ubicacion.model';

@Injectable({ providedIn: 'root' })
export class GestionarUbicacionesUseCase {
  private repo = inject(UbicacionHttpRepository);

  agregar(folio: string, command: AgregarUbicacionCommand): Observable<Ubicacion[]> {
    return this.repo.agregar(folio, command);
  }

  actualizar(folio: string, ubicacionId: string, command: ActualizarUbicacionCommand): Observable<Ubicacion[]> {
    return this.repo.actualizar(folio, ubicacionId, command);
  }

  eliminar(folio: string, ubicacionId: string, version?: number): Observable<void> {
    return this.repo.eliminar(folio, ubicacionId, version);
  }

  listar(folio: string): Observable<Ubicacion[]> {
    return this.repo.listar(folio).pipe(map(res => res.ubicaciones));
  }

  listarConVersion(folio: string): Observable<{ ubicaciones: Ubicacion[]; version: number }> {
    return this.repo.listar(folio);
  }
}

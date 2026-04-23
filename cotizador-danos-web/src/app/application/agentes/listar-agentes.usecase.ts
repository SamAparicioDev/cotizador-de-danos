import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AgentesHttpRepository } from '../../infrastructure/agentes/http/agentes-http.repository';
import { AgentModel } from '../../domain/general-info/model/datos-generales.model';

@Injectable({ providedIn: 'root' })
export class ListarAgentesUseCase {
  private repo = inject(AgentesHttpRepository);

  execute(): Observable<AgentModel[]> {
    return this.repo.listar();
  }
}

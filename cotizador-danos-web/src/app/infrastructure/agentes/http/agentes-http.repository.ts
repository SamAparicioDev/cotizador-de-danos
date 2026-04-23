import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { AgentModel } from '../../../domain/general-info/model/datos-generales.model';
import { AgentesRepositoryPort } from '../../../domain/agentes/port/agentes.repository.port';

@Injectable({ providedIn: 'root' })
export class AgentesHttpRepository implements AgentesRepositoryPort {
  private http = inject(HttpClient);

  listar(): Observable<AgentModel[]> {
    // core-ohs retorna Page<AgentResponse>; mapeamos .content a AgentModel[]
    return this.http
      .get<{ content: AgentModel[] }>('/api/v1/agents')
      .pipe(map(r => r.content ?? []));
  }
}

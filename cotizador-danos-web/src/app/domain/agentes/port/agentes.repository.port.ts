import { Observable } from 'rxjs';
import { AgentModel } from '../../general-info/model/datos-generales.model';

export interface AgentesRepositoryPort {
  listar(): Observable<AgentModel[]>;
}

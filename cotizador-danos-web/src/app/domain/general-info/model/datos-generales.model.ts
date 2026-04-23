export type TipoIdentificacion = 'CEDULA' | 'NIT';

export interface DatosAseguradoModel {
  nombreAsegurado: string;
  tipoIdentificacion: TipoIdentificacion;
  numeroIdentificacion: string;
  domicilio: string;
}

export interface VigenciaModel {
  fechaInicio: string;  // ISO date yyyy-MM-dd
  fechaFin: string;
  diasCobertura: number;
}

export interface AgentModel {
  id: string;
  nombre: string;
  email: string;
  region: string;
  activo: boolean;
}

export interface DatosGeneralesRequest {
  nombreAsegurado: string;
  tipoIdentificacion: TipoIdentificacion;
  numeroIdentificacion: string;
  domicilio: string;
  agenteId: string;
  fechaInicio: string;
  fechaFin: string;
  version: number;
}

export interface DatosGeneralesResponse {
  numeroFolio: string;
  estadoCotizacion: string;
  version: number;
  datosAsegurado: DatosAseguradoModel;
  agenteId: string;
  vigencia: VigenciaModel;
  usuarioModifico: string;
  fechaCreacion: string;
  fechaUltimaActualizacion: string;
}

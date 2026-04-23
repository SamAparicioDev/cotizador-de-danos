export type EstadoCotizacion = 'BORRADOR' | 'EN_PROCESO' | 'CALCULADA';

export interface CotizacionModel {
  numeroFolio: string;
  estadoCotizacion: EstadoCotizacion;
  version: number;
  usuarioModifico: string;
  createdAt: string;
  updatedAt: string;
}

export interface PagedResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  pageNumber: number;
  pageSize: number;
  first: boolean;
  last: boolean;
}

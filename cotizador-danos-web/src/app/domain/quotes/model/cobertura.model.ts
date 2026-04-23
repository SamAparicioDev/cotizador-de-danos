/**
 * Domain models para coberturas y garantías por ubicación.
 * SPEC-005: Selección de Coberturas y Garantías por Ubicación
 */

export interface Cotizacion {
  numeroFolio: string;
  estadoCotizacion: 'BORRADOR' | 'EN_PROCESO' | 'CALCULADA';
  version: number;
  ubicaciones: UbicacionSimple[];
  coberturasPorlubicacion: CoberturaPorUbicacion[];
  updatedAt?: string;
}

export interface UbicacionSimple {
  ubicacionId: string;
  descripcionUbicacion: string;
  giro?: { nombre: string; claveIncendio: string };
}

export interface CoberturaPorUbicacion {
  ubicacionId: string;
  coberturas: Cobertura[];
}

export interface Cobertura {
  coberturaId: string;
  nombre: string;
  sumaAsegurada: number;
  deducible: Deducible;
  tasaBase?: number | null;
  garantias: string[];
}

export interface Deducible {
  tipo: 'porcentaje' | 'monto';
  valor: number;
}

export interface CoberturaDefinicion {
  coberturaId: string;
  nombre: string;
  obligatoria: boolean;
  garantias: GarantiaDefinicion[];
}

export interface GarantiaDefinicion {
  garantiaId: string;
  nombre: string;
}

export interface GuardarCoberturasPayload {
  version: number;
  coberturas: Cobertura[];
}

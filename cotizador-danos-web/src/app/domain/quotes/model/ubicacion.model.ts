export interface Zona {
  tipo: 'CAT' | 'FHM';
  nivel: 'ZONA_1' | 'ZONA_2' | 'ZONA_3';
}

export interface Giro {
  nombre: string;
  claveIncendio: string;
}

export interface Ubicacion {
  ubicacionId: string;
  descripcionUbicacion: string;
  codigoPostal: string;
  zona?: Zona;
  colonia?: string;
  municipio?: string;
  giro: Giro;
  estadoUbicacion: 'COMPLETA' | 'INCOMPLETA';
  fechaCreacion: string;
  fechaActualizacion: string;
}

export interface AgregarUbicacionCommand {
  descripcionUbicacion: string;
  codigoPostal: string;
  giroClave: string;
  giroNombre: string;
}

export interface ActualizarUbicacionCommand {
  descripcionUbicacion: string;
  codigoPostal: string;
  giroClave: string;
  giroNombre: string;
  version: number;
}

export interface Organizacion {
  id: number;
  nombre: string;
  slug: string;
  estado: string;
  logoUrl?: string | null;
  colorPrimario?: string | null;
  colorSecundario?: string | null;
  lema?: string | null;
}

export interface ActualizarBrandingSolicitud {
  logoUrl?: string | null;
  colorPrimario: string;
  colorSecundario: string;
  lema?: string | null;
}

export interface Membresia {
  idUsuario: number;
  nombres: string;
  apellidos: string;
  correo: string;
  activo: boolean;
  cuentaActiva: boolean;
  roles: string[];
}

export interface AgregarMembresiaSolicitud {
  idUsuario: number;
  roles: string[];
}

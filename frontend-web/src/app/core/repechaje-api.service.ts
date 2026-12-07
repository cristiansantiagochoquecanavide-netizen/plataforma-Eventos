import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

export interface EntradaListaEspera {
  id: number;
  idEvento: number;
  nombreEvento: string;
  idParticipante: number;
  nombreParticipante: string;
  correoParticipante: string;
  idTipoEntrada?: number | null;
  nombreTipoEntrada?: string | null;
  estado: 'EN_ESPERA' | 'PROMOVIDO' | 'CANCELADO';
  posicion?: number | null;
  fechaRegistro: string;
  fechaPromocion?: string | null;
}

export interface ResumenListaEspera {
  idEvento: number;
  nombreEvento: string;
  aforoMaximo: number | null;
  inscritosConfirmados: number;
  enEspera: number;
  promovidos: number;
  cancelados: number;
  cola: EntradaListaEspera[];
}

export interface EncuestaRespuesta {
  id: number;
  idEvento: number;
  nombreEvento: string;
  idParticipante: number;
  nombreParticipante: string;
  calificacion: number;
  nps?: number | null;
  comentario?: string | null;
  fechaCreacion: string;
}

export interface ResumenEncuestas {
  idEvento: number;
  nombreEvento: string;
  totalRespuestas: number;
  promedioCalificacion: number;
  promedioNps?: number | null;
  distribucionEstrellas: Record<string, number>;
  respuestas: EncuestaRespuesta[];
}

export interface AnalisisIaEncuestas {
  sentimientoGeneral: string;
  resumenEjecutivo: string;
  puntosFuertes: string[];
  oportunidadesMejora: string[];
  origenAnalisis: string;
}

export interface CuponDescuento {
  id: number;
  idEvento?: number | null;
  nombreEvento: string;
  codigo: string;
  descripcion?: string | null;
  tipoDescuento: 'PORCENTAJE' | 'MONTO_FIJO';
  valor: number;
  cupoMaximo?: number | null;
  usosActuales: number;
  fechaExpiracion?: string | null;
  activo: boolean;
  expirado: boolean;
  agotado: boolean;
}

export interface ValidacionCupon {
  valido: boolean;
  mensaje: string;
  codigo: string;
  tipoDescuento?: string | null;
  valorDescuento?: number | null;
  precioOriginal: number;
  descuentoAplicado: number;
  precioFinal: number;
}

export interface Ponente {
  id: number;
  nombreCompleto: string;
  especialidad?: string | null;
  empresa?: string | null;
  biografia?: string | null;
  fotoUrl?: string | null;
  redSocial?: string | null;
  activo: boolean;
}

export interface PonenteEvento {
  idAsignacion: number;
  idEvento: number;
  idPonente: number;
  nombreCompleto: string;
  especialidad?: string | null;
  empresa?: string | null;
  biografia?: string | null;
  fotoUrl?: string | null;
  redSocial?: string | null;
  temaCharla?: string | null;
  ordenAparicion: number;
}

export type TipoAlertaPush =
  | 'APERTURA_PUERTAS'
  | 'CAMBIO_HORARIO'
  | 'CONFIRMACION_ENTRADA'
  | 'RECORDATORIO'
  | 'LISTA_ESPERA';

export interface AlertaPush {
  id: number;
  idEvento: number;
  nombreEvento: string;
  tipo: TipoAlertaPush;
  titulo: string;
  mensaje: string;
  leida: boolean;
  fechaCreacion: string;
  fechaLectura?: string | null;
}

export interface DifusionPushRespuesta {
  idEvento: number;
  tipo: string;
  destinatariosNotificados: number;
  titulo: string;
}

@Injectable({ providedIn: 'root' })
export class RepechajeApiService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  // Lista de espera
  consultarListaEsperaEvento(idEvento: number) {
    return this.http.get<ResumenListaEspera>(`${this.api}/lista-espera/eventos/${idEvento}`);
  }
  unirseListaEspera(idEvento: number, idTipoEntrada?: number) {
    const params: Record<string, string | number> = {};
    if (idTipoEntrada != null) params['idTipoEntrada'] = idTipoEntrada;
    return this.http.post<EntradaListaEspera>(`${this.api}/lista-espera/eventos/${idEvento}`, {}, { params });
  }
  misSolicitudesListaEspera() {
    return this.http.get<EntradaListaEspera[]>(`${this.api}/lista-espera/mis-solicitudes`);
  }
  promoverListaEspera(id: number) {
    return this.http.post<EntradaListaEspera>(`${this.api}/lista-espera/${id}/promover`, {});
  }
  cancelarListaEspera(id: number) {
    return this.http.patch<EntradaListaEspera>(`${this.api}/lista-espera/${id}/cancelar`, {});
  }

  // Encuestas + IA
  obtenerResumenEncuestas(idEvento: number) {
    return this.http.get<ResumenEncuestas>(`${this.api}/encuestas/eventos/${idEvento}/resumen`);
  }
  analizarEncuestasIa(idEvento: number) {
    return this.http.post<AnalisisIaEncuestas>(`${this.api}/encuestas/eventos/${idEvento}/resumen-ia`, {});
  }
  enviarEncuesta(idEvento: number, body: { calificacion: number; nps?: number | null; comentario?: string }) {
    return this.http.post<EncuestaRespuesta>(`${this.api}/encuestas/eventos/${idEvento}`, body);
  }
  misEncuestas() {
    return this.http.get<EncuestaRespuesta[]>(`${this.api}/encuestas/mis-encuestas`);
  }

  // Cupones
  listarCupones(eventoId?: number) {
    const params: Record<string, number> = {};
    if (eventoId != null) params['eventoId'] = eventoId;
    return this.http.get<CuponDescuento[]>(`${this.api}/cupones`, { params });
  }
  crearCupon(body: Record<string, unknown>) {
    return this.http.post<CuponDescuento>(`${this.api}/cupones`, body);
  }
  actualizarCupon(id: number, body: Record<string, unknown>) {
    return this.http.put<CuponDescuento>(`${this.api}/cupones/${id}`, body);
  }
  cambiarEstadoCupon(id: number, activo: boolean) {
    return this.http.patch<CuponDescuento>(`${this.api}/cupones/${id}/estado`, {}, { params: { activo } });
  }
  validarCupon(body: { idEvento: number; idTipoEntrada?: number | null; codigo: string }) {
    return this.http.post<ValidacionCupon>(`${this.api}/cupones/validar`, body);
  }

  // Ponentes
  listarPonentes(soloActivos = false) {
    return this.http.get<Ponente[]>(`${this.api}/ponentes`, { params: { soloActivos } });
  }
  crearPonente(body: Record<string, unknown>) {
    return this.http.post<Ponente>(`${this.api}/ponentes`, body);
  }
  actualizarPonente(id: number, body: Record<string, unknown>) {
    return this.http.put<Ponente>(`${this.api}/ponentes/${id}`, body);
  }
  eliminarPonente(id: number) {
    return this.http.delete<void>(`${this.api}/ponentes/${id}`);
  }
  listarPonentesEvento(idEvento: number) {
    return this.http.get<PonenteEvento[]>(`${this.api}/ponentes/eventos/${idEvento}`);
  }
  asignarPonenteEvento(idEvento: number, body: { idPonente: number; temaCharla?: string; ordenAparicion?: number }) {
    return this.http.post<PonenteEvento>(`${this.api}/ponentes/eventos/${idEvento}`, body);
  }
  desasignarPonenteEvento(idEvento: number, idPonente: number) {
    return this.http.delete<void>(`${this.api}/ponentes/eventos/${idEvento}/${idPonente}`);
  }

  // Inscripcion con cupon
  inscribirConCupon(idEvento: number, idTipoEntrada?: number | null, codigoCupon?: string | null) {
    const params: Record<string, string | number> = {};
    if (idTipoEntrada != null) params['idTipoEntrada'] = idTipoEntrada;
    if (codigoCupon && codigoCupon.trim()) params['codigoCupon'] = codigoCupon.trim();
    return this.http.post<unknown>(`${this.api}/inscripciones/eventos/${idEvento}`, {}, { params });
  }

  // Alertas Push y Calendario .ics
  listarMisAlertasPush(soloNoLeidas = false) {
    return this.http.get<AlertaPush[]>(`${this.api}/alertas-push/mias`, { params: { soloNoLeidas } });
  }
  marcarAlertaPushLeida(id: number) {
    return this.http.patch<AlertaPush>(`${this.api}/alertas-push/${id}/leer`, {});
  }
  marcarTodasAlertasPushLeidas() {
    return this.http.patch<{ actualizadas: number }>(`${this.api}/alertas-push/leer-todas`, {});
  }
  difundirAlertaPush(idEvento: number, body: { tipo: TipoAlertaPush; titulo?: string; mensaje?: string }) {
    return this.http.post<DifusionPushRespuesta>(`${this.api}/alertas-push/eventos/${idEvento}/difundir`, body);
  }
  descargarCalendarioIcs(idEvento: number) {
    return this.http.get(`${this.api}/calendario/eventos/${idEvento}.ics`, { responseType: 'blob' });
  }
}

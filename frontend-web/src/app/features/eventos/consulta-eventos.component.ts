import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { EventosService } from './servicios/eventos.service';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { Evento } from './modelos/evento.modelo';
import { PonenteEvento, RepechajeApiService, ValidacionCupon } from '../../core/repechaje-api.service';
import { ToastService } from '../../core/toast.service';

interface DisponibilidadEvento {
  idEvento: number;
  aforoMaximo: number | null;
  cuposOcupados: number;
  cuposDisponibles: number | null;
  tieneCupo: boolean;
  estaInscrito: boolean;
  idInscripcionActiva: number | null;
}

@Component({
  selector: 'app-consulta-eventos',
  imports: [DatePipe, DecimalPipe, FormsModule],
  templateUrl: './consulta-eventos.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConsultaEventosComponent implements OnInit {
  private readonly eventosService = inject(EventosService);
  private readonly repechajeApi = inject(RepechajeApiService);
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastService);

  readonly eventos = signal<Evento[]>([]);
  readonly categorias = signal<string[]>([]);
  readonly detalle = signal<Evento | null>(null);
  readonly ponentesDetalle = signal<PonenteEvento[]>([]);
  readonly disponibilidad = signal<DisponibilidadEvento | null>(null);
  readonly validacionCupon = signal<ValidacionCupon | null>(null);
  readonly posicionWaitlist = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly procesandoAccion = signal(false);
  readonly error = signal('');
  readonly consultado = signal(false);

  termino = '';
  categoria = '';
  tipoEntradaId: number | null = null;
  codigoCupon = '';

  calificacion = 5;
  comentarioEncuesta = '';

  ngOnInit() {
    this.buscar();
  }

  buscar() {
    this.consultado.set(true);
    this.cargando.set(true);
    this.eventosService.listarEventos(this.termino, this.categoria).subscribe({
      next: (eventos) => {
        this.eventos.set(eventos);
        this.categorias.set(
          Array.from(new Set(eventos.map((evento) => this.nombreCategoria(evento)))).sort(),
        );
        this.cargando.set(false);
      },
      error: (error) => {
        this.error.set(obtenerMensajeError(error, 'No fue posible consultar los eventos'));
        this.eventos.set([]);
        this.cargando.set(false);
      },
    });
  }

  limpiar() {
    this.termino = '';
    this.categoria = '';
    this.eventos.set([]);
    this.error.set('');
    this.consultado.set(false);
  }

  verDetalle(evento: Evento) {
    this.detalle.set(evento);
    this.ponentesDetalle.set([]);
    this.disponibilidad.set(null);
    this.validacionCupon.set(null);
    this.posicionWaitlist.set(null);
    this.codigoCupon = '';
    this.calificacion = 5;
    this.comentarioEncuesta = '';
    this.tipoEntradaId = evento.tiposEntrada?.[0]?.id ?? null;

    this.repechajeApi.listarPonentesEvento(evento.id).subscribe({
      next: (p) => this.ponentesDetalle.set(p),
      error: () => this.ponentesDetalle.set([]),
    });

    this.http.get<DisponibilidadEvento>(`${environment.apiUrl}/inscripciones/eventos/${evento.id}/disponibilidad`).subscribe({
      next: (disp) => this.disponibilidad.set(disp),
      error: () => this.disponibilidad.set(null),
    });
  }

  cerrarDetalle() {
    this.detalle.set(null);
  }

  descargarCalendarioIcs() {
    const ev = this.detalle();
    if (!ev) return;
    this.repechajeApi.descargarCalendarioIcs(ev.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `evento-${ev.id}.ics`;
        a.click();
        URL.revokeObjectURL(url);
        this.toast.exito('Archivo de calendario (.ics) descargado con recordatorios.');
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo descargar el archivo .ics')),
    });
  }

  aplicarCupon() {
    const ev = this.detalle();
    if (!ev || !this.codigoCupon.trim()) return;
    this.repechajeApi
      .validarCupon({ idEvento: ev.id, idTipoEntrada: this.tipoEntradaId, codigo: this.codigoCupon.trim() })
      .subscribe({
        next: (res) => {
          this.validacionCupon.set(res);
          if (res.valido) this.toast.exito(res.mensaje);
          else this.toast.error(res.mensaje);
        },
        error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo validar el cupón')),
      });
  }

  inscribirse() {
    const ev = this.detalle();
    if (!ev) return;
    this.procesandoAccion.set(true);
    const cupon = this.validacionCupon()?.valido ? this.validacionCupon()!.codigo : null;
    this.repechajeApi.inscribirConCupon(ev.id, this.tipoEntradaId, cupon).subscribe({
      next: () => {
        this.toast.exito('Inscripción confirmada correctamente.');
        this.procesandoAccion.set(false);
        this.verDetalle(ev);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No fue posible completar la inscripción'));
        this.procesandoAccion.set(false);
      },
    });
  }

  unirseListaEspera() {
    const ev = this.detalle();
    if (!ev) return;
    this.procesandoAccion.set(true);
    this.repechajeApi.unirseListaEspera(ev.id, this.tipoEntradaId ?? undefined).subscribe({
      next: (res) => {
        this.posicionWaitlist.set(res.posicion ?? 1);
        this.toast.exito(`Te uniste a la lista de espera en posición #${res.posicion ?? 1}.`);
        this.procesandoAccion.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No fue posible unirte a la lista de espera'));
        this.procesandoAccion.set(false);
      },
    });
  }

  enviarEncuesta() {
    const ev = this.detalle();
    if (!ev) return;
    this.procesandoAccion.set(true);
    this.repechajeApi
      .enviarEncuesta(ev.id, { calificacion: this.calificacion, comentario: this.comentarioEncuesta.trim() || undefined })
      .subscribe({
        next: () => {
          this.toast.exito('¡Gracias! Tu encuesta de satisfacción fue registrada.');
          this.comentarioEncuesta = '';
          this.procesandoAccion.set(false);
        },
        error: (err) => {
          this.toast.error(obtenerMensajeError(err, 'No fue posible enviar la encuesta'));
          this.procesandoAccion.set(false);
        },
      });
  }

  nombreCategoria(evento: Evento) {
    return evento.categoria?.nombre ?? evento.categoriaNombre ?? 'GENERAL';
  }
}

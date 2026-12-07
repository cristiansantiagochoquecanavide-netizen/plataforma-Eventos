import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { AnalisisIaEncuestas, RepechajeApiService, ResumenEncuestas } from '../../core/repechaje-api.service';
import { ToastService } from '../../core/toast.service';
import { Evento } from '../eventos/modelos/evento.modelo';
import { EventosService } from '../eventos/servicios/eventos.service';

@Component({
  selector: 'app-encuestas',
  imports: [FormsModule, DatePipe, DecimalPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="page-heading">
      <p class="eyebrow">Feedback Post-Evento e Inteligencia Artificial</p>
      <h1>Encuestas de satisfacción + IA</h1>
      <p>Consulta calificaciones, distribución de estrellas, NPS y genera un resumen inteligente de comentarios.</p>
    </section>

    <section class="card" style="margin-bottom:18px;">
      <div style="display:flex;gap:12px;align-items:end;flex-wrap:wrap;">
        <label style="flex:1;min-width:260px;">
          Evento a analizar
          <select [ngModel]="eventoSeleccionadoId()" (ngModelChange)="seleccionarEvento($event)">
            <option [ngValue]="null">-- Selecciona un evento --</option>
            @for (ev of eventos(); track ev.id) {
              <option [ngValue]="ev.id">{{ ev.nombre }}</option>
            }
          </select>
        </label>
        <button type="button" (click)="cargarResumen()" [disabled]="!eventoSeleccionadoId() || cargando()">
          Actualizar
        </button>
        <button type="button" class="primary" (click)="analizarConIa()" [disabled]="!eventoSeleccionadoId() || analizando()" style="color:#fff;">
          {{ analizando() ? 'Analizando con IA...' : 'Generar resumen IA' }}
        </button>
      </div>
    </section>

    @if (resumen(); as r) {
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:14px;margin-bottom:18px;">
        <article class="card">
          <small style="color:var(--muted);">Promedio general</small>
          <h2 style="margin:6px 0 0;color:var(--brand);">{{ r.promedioCalificacion | number: '1.1-2' }} / 5 ★</h2>
        </article>
        <article class="card">
          <small style="color:var(--muted);">Total respuestas</small>
          <h2 style="margin:6px 0 0;">{{ r.totalRespuestas }}</h2>
        </article>
        <article class="card">
          <small style="color:var(--muted);">NPS promedio</small>
          <h2 style="margin:6px 0 0;">{{ r.promedioNps !== null && r.promedioNps !== undefined ? (r.promedioNps | number: '1.1-1') + ' / 10' : 'N/A' }}</h2>
        </article>
      </div>

      @if (analisisIa(); as ia) {
        <section class="card" style="margin-bottom:18px;border-left:5px solid var(--brand);background:var(--brand-soft);">
          <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
            <h2 style="margin:0;">Resumen Inteligente (IA)</h2>
            <span class="role-chip">Sentimiento: {{ ia.sentimientoGeneral }} · {{ ia.origenAnalisis }}</span>
          </div>
          <p style="margin:12px 0;font-weight:600;">{{ ia.resumenEjecutivo }}</p>
          <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:14px;">
            <div style="background:#fff;padding:12px 14px;border-radius:10px;">
              <strong style="color:var(--success);">Puntos fuertes</strong>
              <ul style="margin:8px 0 0;padding-left:18px;">
                @for (p of ia.puntosFuertes; track $index) {
                  <li>{{ p }}</li>
                }
              </ul>
            </div>
            <div style="background:#fff;padding:12px 14px;border-radius:10px;">
              <strong style="color:var(--amber);">Oportunidades de mejora</strong>
              <ul style="margin:8px 0 0;padding-left:18px;">
                @for (m of ia.oportunidadesMejora; track $index) {
                  <li>{{ m }}</li>
                }
              </ul>
            </div>
          </div>
        </section>
      }

      <div style="display:grid;grid-template-columns:minmax(260px,340px) 1fr;gap:18px;align-items:start;">
        <section class="card">
          <div class="card-title"><h2>Distribución</h2></div>
          @for (estrella of [5, 4, 3, 2, 1]; track estrella) {
            <div style="display:flex;align-items:center;gap:10px;margin-bottom:10px;">
              <span style="width:42px;font-weight:700;">{{ estrella }} ★</span>
              <div style="flex:1;height:10px;background:#e6ece8;border-radius:999px;overflow:hidden;">
                <div
                  [style.width.%]="r.totalRespuestas > 0 ? ((r.distribucionEstrellas[estrella] || 0) / r.totalRespuestas) * 100 : 0"
                  style="height:100%;background:var(--brand);"
                ></div>
              </div>
              <span style="width:28px;text-align:right;font-weight:700;">{{ r.distribucionEstrellas[estrella] || 0 }}</span>
            </div>
          }
        </section>

        <section class="card">
          <div class="card-title"><h2>Comentarios de asistentes</h2></div>
          @if (r.respuestas.length === 0) {
            <p style="color:var(--muted);">Aún no hay respuestas registradas para este evento.</p>
          } @else {
            <div style="display:grid;gap:12px;">
              @for (item of r.respuestas; track item.id) {
                <article style="border:1px solid var(--line);border-radius:10px;padding:12px 14px;">
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                    <strong>{{ item.nombreParticipante }}</strong>
                    <span style="color:var(--amber);font-weight:800;">{{ '★'.repeat(item.calificacion) }}{{ '☆'.repeat(5 - item.calificacion) }}</span>
                  </div>
                  <p style="margin:8px 0 4px;">{{ item.comentario || 'Sin comentario escrito.' }}</p>
                  <small style="color:var(--muted);">
                    {{ item.fechaCreacion | date: 'dd/MM/yyyy HH:mm' }}
                    @if (item.nps !== null && item.nps !== undefined) {
                      · NPS: {{ item.nps }}/10
                    }
                  </small>
                </article>
              }
            </div>
          }
        </section>
      </div>
    }
  `,
})
export class EncuestasComponent implements OnInit {
  private readonly eventosService = inject(EventosService);
  private readonly api = inject(RepechajeApiService);
  private readonly toast = inject(ToastService);

  readonly eventos = signal<Evento[]>([]);
  readonly eventoSeleccionadoId = signal<number | null>(null);
  readonly resumen = signal<ResumenEncuestas | null>(null);
  readonly analisisIa = signal<AnalisisIaEncuestas | null>(null);
  readonly cargando = signal(false);
  readonly analizando = signal(false);

  ngOnInit() {
    this.eventosService.listarEventos().subscribe({
      next: (lista) => {
        this.eventos.set(lista);
        const cumbre = lista.find((e) => e.nombre.toLowerCase().includes('cumbre')) ?? lista[0];
        if (cumbre) this.seleccionarEvento(cumbre.id);
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudieron cargar los eventos')),
    });
  }

  seleccionarEvento(id: number | null) {
    this.eventoSeleccionadoId.set(id);
    this.analisisIa.set(null);
    if (id) this.cargarResumen();
    else this.resumen.set(null);
  }

  cargarResumen() {
    const id = this.eventoSeleccionadoId();
    if (!id) return;
    this.cargando.set(true);
    this.api.obtenerResumenEncuestas(id).subscribe({
      next: (r) => {
        this.resumen.set(r);
        this.cargando.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No se pudieron cargar las encuestas'));
        this.cargando.set(false);
      },
    });
  }

  analizarConIa() {
    const id = this.eventoSeleccionadoId();
    if (!id) return;
    this.analizando.set(true);
    this.api.analizarEncuestasIa(id).subscribe({
      next: (ia) => {
        this.analisisIa.set(ia);
        this.toast.exito('Resumen de encuestas generado con IA.');
        this.analizando.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No fue posible analizar las encuestas con IA'));
        this.analizando.set(false);
      },
    });
  }
}

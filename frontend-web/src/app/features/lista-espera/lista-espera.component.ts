import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { RepechajeApiService, ResumenListaEspera } from '../../core/repechaje-api.service';
import { ToastService } from '../../core/toast.service';
import { Evento } from '../eventos/modelos/evento.modelo';
import { EventosService } from '../eventos/servicios/eventos.service';

@Component({
  selector: 'app-lista-espera',
  imports: [FormsModule, DatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="page-heading">
      <p class="eyebrow">Gestión de Aforo y Cupos</p>
      <h1>Lista de espera (Waitlist)</h1>
      <p>Administra la cola de espera por evento, consulta métricas y promueve participantes cuando se liberan cupos.</p>
    </section>

    <section class="card" style="margin-bottom:18px;">
      <div style="display:flex;gap:12px;align-items:end;flex-wrap:wrap;">
        <label style="flex:1;min-width:260px;">
          Seleccionar evento
          <select [ngModel]="eventoSeleccionadoId()" (ngModelChange)="seleccionarEvento($event)">
            <option [ngValue]="null">-- Selecciona un evento --</option>
            @for (ev of eventos(); track ev.id) {
              <option [ngValue]="ev.id">{{ ev.nombre }} ({{ ev.estado }})</option>
            }
          </select>
        </label>
        <button type="button" (click)="cargarResumen()" [disabled]="!eventoSeleccionadoId() || cargando()">
          {{ cargando() ? 'Actualizando...' : 'Actualizar cola' }}
        </button>
      </div>
    </section>

    @if (resumen(); as r) {
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:14px;margin-bottom:18px;">
        <article class="card">
          <small style="color:var(--muted);">Aforo / Inscritos</small>
          <h2 style="margin:6px 0 0;">{{ r.inscritosConfirmados }} / {{ r.aforoMaximo ?? '∞' }}</h2>
        </article>
        <article class="card">
          <small style="color:var(--muted);">En espera</small>
          <h2 style="margin:6px 0 0;color:var(--amber);">{{ r.enEspera }}</h2>
        </article>
        <article class="card">
          <small style="color:var(--muted);">Promovidos</small>
          <h2 style="margin:6px 0 0;color:var(--success);">{{ r.promovidos }}</h2>
        </article>
        <article class="card">
          <small style="color:var(--muted);">Cancelados</small>
          <h2 style="margin:6px 0 0;color:var(--muted);">{{ r.cancelados }}</h2>
        </article>
      </div>

      <section class="card">
        <div class="card-title">
          <h2>Cola de espera — {{ r.nombreEvento }}</h2>
        </div>

        @if (r.cola.length === 0) {
          <p style="color:var(--muted);">No hay participantes registrados en la lista de espera para este evento.</p>
        } @else {
          <div style="overflow-x:auto;">
            <table class="data-table" style="width:100%;border-collapse:collapse;">
              <thead>
                <tr style="text-align:left;border-bottom:1px solid var(--line);">
                  <th style="padding:10px;">Pos.</th>
                  <th style="padding:10px;">Participante</th>
                  <th style="padding:10px;">Entrada</th>
                  <th style="padding:10px;">Estado</th>
                  <th style="padding:10px;">Registro</th>
                  <th style="padding:10px;">Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (item of r.cola; track item.id) {
                  <tr style="border-bottom:1px solid var(--line);">
                    <td style="padding:10px;font-weight:800;">{{ item.posicion ? '#' + item.posicion : '—' }}</td>
                    <td style="padding:10px;">
                      <strong>{{ item.nombreParticipante }}</strong><br />
                      <small style="color:var(--muted);">{{ item.correoParticipante }}</small>
                    </td>
                    <td style="padding:10px;">{{ item.nombreTipoEntrada || 'General' }}</td>
                    <td style="padding:10px;">
                      <span class="role-chip">{{ item.estado }}</span>
                    </td>
                    <td style="padding:10px;">{{ item.fechaRegistro | date: 'dd/MM/yyyy HH:mm' }}</td>
                    <td style="padding:10px;">
                      @if (item.estado === 'EN_ESPERA') {
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                          <button type="button" class="primary" (click)="promover(item.id)" style="color:#fff;font-size:0.82rem;">
                            Promover
                          </button>
                          <button type="button" (click)="cancelar(item.id)" style="font-size:0.82rem;color:var(--danger);">
                            Cancelar
                          </button>
                        </div>
                      } @else {
                        <small style="color:var(--muted);">
                          {{ item.fechaPromocion ? ('Promovido ' + (item.fechaPromocion | date: 'dd/MM HH:mm')) : 'Sin acciones' }}
                        </small>
                      }
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    }
  `,
})
export class ListaEsperaComponent implements OnInit {
  private readonly eventosService = inject(EventosService);
  private readonly api = inject(RepechajeApiService);
  private readonly toast = inject(ToastService);

  readonly eventos = signal<Evento[]>([]);
  readonly eventoSeleccionadoId = signal<number | null>(null);
  readonly resumen = signal<ResumenListaEspera | null>(null);
  readonly cargando = signal(false);

  ngOnInit() {
    this.eventosService.listarEventos().subscribe({
      next: (lista) => {
        this.eventos.set(lista);
        const masterclass = lista.find((e) => e.nombre.toLowerCase().includes('masterclass')) ?? lista[0];
        if (masterclass) {
          this.seleccionarEvento(masterclass.id);
        }
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudieron cargar los eventos')),
    });
  }

  seleccionarEvento(id: number | null) {
    this.eventoSeleccionadoId.set(id);
    if (id) this.cargarResumen();
    else this.resumen.set(null);
  }

  cargarResumen() {
    const id = this.eventoSeleccionadoId();
    if (!id) return;
    this.cargando.set(true);
    this.api.consultarListaEsperaEvento(id).subscribe({
      next: (res) => {
        this.resumen.set(res);
        this.cargando.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No se pudo cargar la lista de espera'));
        this.cargando.set(false);
      },
    });
  }

  promover(id: number) {
    this.api.promoverListaEspera(id).subscribe({
      next: () => {
        this.toast.exito('Participante promovido a inscripción confirmada.');
        this.cargarResumen();
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No fue posible promover al participante')),
    });
  }

  cancelar(id: number) {
    this.api.cancelarListaEspera(id).subscribe({
      next: () => {
        this.toast.exito('Solicitud cancelada de la lista de espera.');
        this.cargarResumen();
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No fue posible cancelar la solicitud')),
    });
  }
}

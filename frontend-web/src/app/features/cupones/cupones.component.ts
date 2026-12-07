import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { CuponDescuento, RepechajeApiService } from '../../core/repechaje-api.service';
import { ToastService } from '../../core/toast.service';
import { Evento } from '../eventos/modelos/evento.modelo';
import { EventosService } from '../eventos/servicios/eventos.service';

@Component({
  selector: 'app-cupones',
  imports: [FormsModule, DatePipe, DecimalPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="page-heading">
      <p class="eyebrow">Promociones y Entradas</p>
      <h1>Cupones de descuento</h1>
      <p>Crea, edita y activa o desactiva códigos promocionales por porcentaje o monto fijo.</p>
    </section>

    <div style="display:grid;grid-template-columns:minmax(300px,380px) 1fr;gap:18px;align-items:start;">
      <section class="card">
        <div class="card-title">
          <h2>{{ editandoId() ? 'Editar cupón' : 'Nuevo cupón' }}</h2>
        </div>

        <form (ngSubmit)="guardar()" style="display:grid;gap:12px;">
          <label>
            Código *
            <input type="text" name="codigo" [(ngModel)]="codigo" required maxlength="40" placeholder="EJ: VERANO25" style="text-transform:uppercase;" />
          </label>

          <label>
            Evento (opcional)
            <select name="idEvento" [(ngModel)]="idEvento">
              <option [ngValue]="null">Todos los eventos de la organización</option>
              @for (ev of eventos(); track ev.id) {
                <option [ngValue]="ev.id">{{ ev.nombre }}</option>
              }
            </select>
          </label>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <label>
              Tipo *
              <select name="tipoDescuento" [(ngModel)]="tipoDescuento">
                <option value="PORCENTAJE">Porcentaje (%)</option>
                <option value="MONTO_FIJO">Monto fijo (Bs)</option>
              </select>
            </label>
            <label>
              Valor *
              <input type="number" name="valor" [(ngModel)]="valor" min="0.01" step="0.01" required />
            </label>
          </div>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <label>
              Cupo máximo
              <input type="number" name="cupoMaximo" [(ngModel)]="cupoMaximo" min="1" placeholder="Sin límite" />
            </label>
            <label>
              Expira (opcional)
              <input type="datetime-local" name="fechaExpiracionLocal" [(ngModel)]="fechaExpiracionLocal" />
            </label>
          </div>

          <label>
            Descripción
            <input type="text" name="descripcion" [(ngModel)]="descripcion" maxlength="255" placeholder="Descuento especial para inscritos tempranos" />
          </label>

          <div style="display:flex;gap:8px;">
            <button type="submit" class="primary" [disabled]="guardando()" style="color:#fff;">
              {{ guardando() ? 'Guardando...' : (editandoId() ? 'Actualizar' : 'Crear cupón') }}
            </button>
            @if (editandoId()) {
              <button type="button" (click)="limpiarFormulario()">Cancelar</button>
            }
          </div>
        </form>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>Cupones registrados ({{ cupones().length }})</h2>
        </div>

        @if (cupones().length === 0) {
          <p style="color:var(--muted);">No hay cupones registrados todavía.</p>
        } @else {
          <div style="overflow-x:auto;">
            <table style="width:100%;border-collapse:collapse;">
              <thead>
                <tr style="text-align:left;border-bottom:1px solid var(--line);">
                  <th style="padding:10px;">Código</th>
                  <th style="padding:10px;">Descuento</th>
                  <th style="padding:10px;">Alcance</th>
                  <th style="padding:10px;">Usos</th>
                  <th style="padding:10px;">Estado</th>
                  <th style="padding:10px;">Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (c of cupones(); track c.id) {
                  <tr style="border-bottom:1px solid var(--line);">
                    <td style="padding:10px;">
                      <strong>{{ c.codigo }}</strong><br />
                      <small style="color:var(--muted);">{{ c.descripcion || 'Sin descripción' }}</small>
                    </td>
                    <td style="padding:10px;font-weight:700;">
                      {{ c.tipoDescuento === 'PORCENTAJE' ? (c.valor | number: '1.0-2') + '%' : 'Bs ' + (c.valor | number: '1.2-2') }}
                    </td>
                    <td style="padding:10px;">
                      {{ c.nombreEvento }}
                      @if (c.fechaExpiracion) {
                        <br /><small style="color:var(--muted);">Hasta {{ c.fechaExpiracion | date: 'dd/MM/yyyy' }}</small>
                      }
                    </td>
                    <td style="padding:10px;">{{ c.usosActuales }} / {{ c.cupoMaximo ?? '∞' }}</td>
                    <td style="padding:10px;">
                      @if (!c.activo) {
                        <span class="role-chip" style="background:var(--danger-soft);color:var(--danger);">INACTIVO</span>
                      } @else if (c.expirado) {
                        <span class="role-chip" style="background:var(--amber-soft);color:#8a5a00;">EXPIRADO</span>
                      } @else if (c.agotado) {
                        <span class="role-chip" style="background:var(--amber-soft);color:#8a5a00;">AGOTADO</span>
                      } @else {
                        <span class="role-chip" style="background:var(--success-soft);color:var(--success);">ACTIVO</span>
                      }
                    </td>
                    <td style="padding:10px;">
                      <div style="display:flex;gap:6px;flex-wrap:wrap;">
                        <button type="button" (click)="editar(c)" style="font-size:0.8rem;">Editar</button>
                        <button type="button" (click)="alternarEstado(c)" style="font-size:0.8rem;">
                          {{ c.activo ? 'Desactivar' : 'Activar' }}
                        </button>
                      </div>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    </div>
  `,
})
export class CuponesComponent implements OnInit {
  private readonly api = inject(RepechajeApiService);
  private readonly eventosService = inject(EventosService);
  private readonly toast = inject(ToastService);

  readonly cupones = signal<CuponDescuento[]>([]);
  readonly eventos = signal<Evento[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly guardando = signal(false);

  codigo = '';
  idEvento: number | null = null;
  tipoDescuento: 'PORCENTAJE' | 'MONTO_FIJO' = 'PORCENTAJE';
  valor = 10;
  cupoMaximo: number | null = null;
  fechaExpiracionLocal = '';
  descripcion = '';

  ngOnInit() {
    this.eventosService.listarEventos().subscribe({ next: (ev) => this.eventos.set(ev) });
    this.cargar();
  }

  cargar() {
    this.api.listarCupones().subscribe({
      next: (lista) => this.cupones.set(lista),
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudieron cargar los cupones')),
    });
  }

  editar(c: CuponDescuento) {
    this.editandoId.set(c.id);
    this.codigo = c.codigo;
    this.idEvento = c.idEvento ?? null;
    this.tipoDescuento = c.tipoDescuento;
    this.valor = c.valor;
    this.cupoMaximo = c.cupoMaximo ?? null;
    this.descripcion = c.descripcion ?? '';
    this.fechaExpiracionLocal = c.fechaExpiracion ? c.fechaExpiracion.slice(0, 16) : '';
  }

  limpiarFormulario() {
    this.editandoId.set(null);
    this.codigo = '';
    this.idEvento = null;
    this.tipoDescuento = 'PORCENTAJE';
    this.valor = 10;
    this.cupoMaximo = null;
    this.fechaExpiracionLocal = '';
    this.descripcion = '';
  }

  guardar() {
    if (!this.codigo.trim()) {
      this.toast.error('Ingresa un código para el cupón.');
      return;
    }
    this.guardando.set(true);
    const body = {
      idEvento: this.idEvento,
      codigo: this.codigo.trim().toUpperCase(),
      descripcion: this.descripcion.trim() || null,
      tipoDescuento: this.tipoDescuento,
      valor: Number(this.valor),
      cupoMaximo: this.cupoMaximo ? Number(this.cupoMaximo) : null,
      fechaExpiracion: this.fechaExpiracionLocal ? new Date(this.fechaExpiracionLocal).toISOString() : null,
      activo: true,
    };

    const id = this.editandoId();
    const obs = id ? this.api.actualizarCupon(id, body) : this.api.crearCupon(body);
    obs.subscribe({
      next: () => {
        this.toast.exito(id ? 'Cupón actualizado correctamente.' : 'Cupón creado correctamente.');
        this.limpiarFormulario();
        this.cargar();
        this.guardando.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No fue posible guardar el cupón'));
        this.guardando.set(false);
      },
    });
  }

  alternarEstado(c: CuponDescuento) {
    this.api.cambiarEstadoCupon(c.id, !c.activo).subscribe({
      next: () => {
        this.toast.exito(c.activo ? 'Cupón desactivado.' : 'Cupón activado.');
        this.cargar();
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo cambiar el estado del cupón')),
    });
  }
}

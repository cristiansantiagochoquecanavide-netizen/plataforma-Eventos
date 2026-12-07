import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { Ponente, PonenteEvento, RepechajeApiService } from '../../core/repechaje-api.service';
import { ToastService } from '../../core/toast.service';
import { Evento } from '../eventos/modelos/evento.modelo';
import { EventosService } from '../eventos/servicios/eventos.service';

@Component({
  selector: 'app-ponentes',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="page-heading">
      <p class="eyebrow">Speakers y Expositores</p>
      <h1>Gestión de Ponentes</h1>
      <p>Administra el catálogo de expositores de tu organización y asígnalos a los eventos publicados.</p>
    </section>

    <div style="display:grid;grid-template-columns:minmax(300px,380px) 1fr;gap:18px;align-items:start;margin-bottom:22px;">
      <section class="card">
        <div class="card-title">
          <h2>{{ editandoId() ? 'Editar ponente' : 'Nuevo ponente' }}</h2>
        </div>

        <form (ngSubmit)="guardarPonente()" style="display:grid;gap:12px;">
          <label>
            Nombre completo *
            <input type="text" name="nombreCompleto" [(ngModel)]="nombreCompleto" required maxlength="150" placeholder="Dra. Sofía Álvarez" />
          </label>
          <label>
            Especialidad
            <input type="text" name="especialidad" [(ngModel)]="especialidad" maxlength="120" placeholder="Inteligencia Artificial" />
          </label>
          <label>
            Empresa / Institución
            <input type="text" name="empresa" [(ngModel)]="empresa" maxlength="120" placeholder="DeepTech Latam" />
          </label>
          <label>
            URL de fotografía
            <input type="url" name="fotoUrl" [(ngModel)]="fotoUrl" maxlength="500" placeholder="https://..." />
          </label>
          <label>
            Red social / LinkedIn
            <input type="url" name="redSocial" [(ngModel)]="redSocial" maxlength="255" placeholder="https://linkedin.com/in/..." />
          </label>
          <label>
            Biografía
            <textarea name="biografia" [(ngModel)]="biografia" rows="3" placeholder="Breve reseña profesional..."></textarea>
          </label>

          <div style="display:flex;gap:8px;">
            <button type="submit" class="primary" [disabled]="guardando()" style="color:#fff;">
              {{ guardando() ? 'Guardando...' : (editandoId() ? 'Actualizar' : 'Crear ponente') }}
            </button>
            @if (editandoId()) {
              <button type="button" (click)="limpiar()">Cancelar</button>
            }
          </div>
        </form>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>Catálogo de ponentes ({{ ponentes().length }})</h2>
        </div>

        @if (ponentes().length === 0) {
          <p style="color:var(--muted);">No hay ponentes registrados aún.</p>
        } @else {
          <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:14px;">
            @for (p of ponentes(); track p.id) {
              <article style="border:1px solid var(--line);border-radius:12px;padding:14px;display:grid;gap:8px;">
                <div style="display:flex;gap:12px;align-items:center;">
                  @if (p.fotoUrl) {
                    <img [src]="p.fotoUrl" [alt]="p.nombreCompleto" style="width:48px;height:48px;border-radius:50%;object-fit:cover;" />
                  } @else {
                    <div style="width:48px;height:48px;border-radius:50%;background:var(--brand);color:#fff;display:grid;place-items:center;font-weight:800;">
                      {{ p.nombreCompleto.slice(0, 1).toUpperCase() }}
                    </div>
                  }
                  <div>
                    <strong>{{ p.nombreCompleto }}</strong><br />
                    <small style="color:var(--brand);font-weight:700;">{{ p.especialidad || 'Expositor' }}</small>
                    @if (p.empresa) {
                      <br /><small style="color:var(--muted);">{{ p.empresa }}</small>
                    }
                  </div>
                </div>
                @if (p.biografia) {
                  <p style="margin:0;font-size:0.86rem;color:var(--muted);">{{ p.biografia }}</p>
                }
                <div style="display:flex;gap:8px;margin-top:4px;">
                  <button type="button" (click)="editar(p)" style="font-size:0.8rem;">Editar</button>
                  <button type="button" (click)="eliminar(p.id)" style="font-size:0.8rem;color:var(--danger);">Eliminar</button>
                </div>
              </article>
            }
          </div>
        }
      </section>
    </div>

    <section class="card">
      <div class="card-title">
        <h2>Asignación de ponentes a eventos</h2>
      </div>

      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:12px;align-items:end;margin-bottom:16px;">
        <label>
          Evento
          <select [ngModel]="eventoId()" (ngModelChange)="seleccionarEvento($event)">
            <option [ngValue]="null">-- Selecciona un evento --</option>
            @for (ev of eventos(); track ev.id) {
              <option [ngValue]="ev.id">{{ ev.nombre }}</option>
            }
          </select>
        </label>
        <label>
          Ponente a asignar
          <select [(ngModel)]="ponenteAsignarId">
            <option [ngValue]="null">-- Selecciona un ponente --</option>
            @for (p of ponentes(); track p.id) {
              <option [ngValue]="p.id">{{ p.nombreCompleto }} ({{ p.especialidad || 'Speaker' }})</option>
            }
          </select>
        </label>
        <label>
          Tema de la charla
          <input type="text" [(ngModel)]="temaCharla" placeholder="Ej: Keynote de apertura" />
        </label>
        <button type="button" class="primary" (click)="asignar()" [disabled]="!eventoId() || !ponenteAsignarId" style="color:#fff;">
          Asignar al evento
        </button>
      </div>

      @if (eventoId()) {
        @if (ponentesEvento().length === 0) {
          <p style="color:var(--muted);">Este evento todavía no tiene ponentes asignados.</p>
        } @else {
          <div style="display:grid;gap:10px;">
            @for (pe of ponentesEvento(); track pe.idAsignacion) {
              <div style="display:flex;justify-content:space-between;align-items:center;border:1px solid var(--line);border-radius:10px;padding:12px 14px;gap:12px;">
                <div>
                  <strong>#{{ pe.ordenAparicion }} · {{ pe.nombreCompleto }}</strong>
                  <span style="color:var(--muted);"> — {{ pe.especialidad }} ({{ pe.empresa || 'Independiente' }})</span>
                  @if (pe.temaCharla) {
                    <br /><small style="color:var(--brand);font-weight:700;">Tema: {{ pe.temaCharla }}</small>
                  }
                </div>
                <button type="button" (click)="desasignar(pe.idPonente)" style="font-size:0.8rem;color:var(--danger);">Quitar</button>
              </div>
            }
          </div>
        }
      }
    </section>
  `,
})
export class PonentesComponent implements OnInit {
  private readonly api = inject(RepechajeApiService);
  private readonly eventosService = inject(EventosService);
  private readonly toast = inject(ToastService);

  readonly ponentes = signal<Ponente[]>([]);
  readonly eventos = signal<Evento[]>([]);
  readonly ponentesEvento = signal<PonenteEvento[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly eventoId = signal<number | null>(null);
  readonly guardando = signal(false);

  nombreCompleto = '';
  especialidad = '';
  empresa = '';
  fotoUrl = '';
  redSocial = '';
  biografia = '';

  ponenteAsignarId: number | null = null;
  temaCharla = '';

  ngOnInit() {
    this.cargarPonentes();
    this.eventosService.listarEventos().subscribe({
      next: (ev) => {
        this.eventos.set(ev);
        if (ev.length > 0) this.seleccionarEvento(ev[0].id);
      },
    });
  }

  cargarPonentes() {
    this.api.listarPonentes().subscribe({
      next: (lista) => this.ponentes.set(lista),
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudieron cargar los ponentes')),
    });
  }

  editar(p: Ponente) {
    this.editandoId.set(p.id);
    this.nombreCompleto = p.nombreCompleto;
    this.especialidad = p.especialidad ?? '';
    this.empresa = p.empresa ?? '';
    this.fotoUrl = p.fotoUrl ?? '';
    this.redSocial = p.redSocial ?? '';
    this.biografia = p.biografia ?? '';
  }

  limpiar() {
    this.editandoId.set(null);
    this.nombreCompleto = '';
    this.especialidad = '';
    this.empresa = '';
    this.fotoUrl = '';
    this.redSocial = '';
    this.biografia = '';
  }

  guardarPonente() {
    if (!this.nombreCompleto.trim()) {
      this.toast.error('El nombre completo es obligatorio.');
      return;
    }
    this.guardando.set(true);
    const body = {
      nombreCompleto: this.nombreCompleto.trim(),
      especialidad: this.especialidad.trim() || null,
      empresa: this.empresa.trim() || null,
      fotoUrl: this.fotoUrl.trim() || null,
      redSocial: this.redSocial.trim() || null,
      biografia: this.biografia.trim() || null,
      activo: true,
    };
    const id = this.editandoId();
    const obs = id ? this.api.actualizarPonente(id, body) : this.api.crearPonente(body);
    obs.subscribe({
      next: () => {
        this.toast.exito(id ? 'Ponente actualizado.' : 'Ponente creado.');
        this.limpiar();
        this.cargarPonentes();
        this.guardando.set(false);
      },
      error: (err) => {
        this.toast.error(obtenerMensajeError(err, 'No se pudo guardar el ponente'));
        this.guardando.set(false);
      },
    });
  }

  eliminar(id: number) {
    this.api.eliminarPonente(id).subscribe({
      next: () => {
        this.toast.exito('Ponente eliminado.');
        this.cargarPonentes();
        if (this.eventoId()) this.cargarPonentesEvento(this.eventoId()!);
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo eliminar el ponente')),
    });
  }

  seleccionarEvento(id: number | null) {
    this.eventoId.set(id);
    if (id) this.cargarPonentesEvento(id);
    else this.ponentesEvento.set([]);
  }

  cargarPonentesEvento(idEvento: number) {
    this.api.listarPonentesEvento(idEvento).subscribe({
      next: (lista) => this.ponentesEvento.set(lista),
      error: () => this.ponentesEvento.set([]),
    });
  }

  asignar() {
    const idEv = this.eventoId();
    if (!idEv || !this.ponenteAsignarId) return;
    this.api
      .asignarPonenteEvento(idEv, {
        idPonente: this.ponenteAsignarId,
        temaCharla: this.temaCharla.trim() || undefined,
        ordenAparicion: this.ponentesEvento().length + 1,
      })
      .subscribe({
        next: () => {
          this.toast.exito('Ponente asignado al evento.');
          this.temaCharla = '';
          this.cargarPonentesEvento(idEv);
        },
        error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo asignar el ponente')),
      });
  }

  desasignar(idPonente: number) {
    const idEv = this.eventoId();
    if (!idEv) return;
    this.api.desasignarPonenteEvento(idEv, idPonente).subscribe({
      next: () => {
        this.toast.exito('Ponente retirado del evento.');
        this.cargarPonentesEvento(idEv);
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo quitar el ponente')),
    });
  }
}

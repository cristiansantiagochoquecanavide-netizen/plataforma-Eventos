import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BrandingService } from '../../core/branding.service';
import { obtenerMensajeError } from '../../core/mensajes-error';
import { ToastService } from '../../core/toast.service';
import { OrganizacionesService } from './servicios/organizaciones.service';

@Component({
  selector: 'app-branding-organizacion',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="page-heading">
      <p class="eyebrow">Personalización SaaS Multi-Tenant</p>
      <h1>Branding White-Label</h1>
      <p>Personaliza los colores, logo y lema de tu organización. Se aplican al panel web y a los certificados PDF.</p>
    </section>

    <div class="grid-two" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:20px;">
      <section class="card">
        <div class="card-title">
          <h2>Identidad visual</h2>
        </div>

        <form (ngSubmit)="guardar()" class="form-grid" style="display:grid;gap:14px;">
          <label>
            URL o ruta local del logotipo (PNG/JPG/SVG)
            <input type="text" name="logoUrl" [(ngModel)]="logoUrl" placeholder="/branding/logo-principal.svg" />
          </label>

          <label>
            Lema o subtítulo institucional
            <input type="text" name="lema" [(ngModel)]="lema" maxlength="200" placeholder="Experiencias memorables con gestión inteligente" />
          </label>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;">
            <label>
              Color primario
              <div style="display:flex;gap:8px;align-items:center;">
                <input type="color" name="colorPrimarioPicker" [(ngModel)]="colorPrimario" (ngModelChange)="previsualizar()" style="width:48px;height:40px;padding:2px;border-radius:8px;border:1px solid var(--line);" />
                <input type="text" name="colorPrimario" [(ngModel)]="colorPrimario" (ngModelChange)="previsualizar()" maxlength="7" />
              </div>
            </label>

            <label>
              Color secundario / acento
              <div style="display:flex;gap:8px;align-items:center;">
                <input type="color" name="colorSecundarioPicker" [(ngModel)]="colorSecundario" (ngModelChange)="previsualizar()" style="width:48px;height:40px;padding:2px;border-radius:8px;border:1px solid var(--line);" />
                <input type="text" name="colorSecundario" [(ngModel)]="colorSecundario" (ngModelChange)="previsualizar()" maxlength="7" />
              </div>
            </label>
          </div>

          <div>
            <small style="color:var(--muted);display:block;margin-bottom:8px;">Paletas rápidas:</small>
            <div style="display:flex;flex-wrap:wrap;gap:8px;">
              @for (p of paletas; track p.nombre) {
                <button type="button" (click)="aplicarPaleta(p.primario, p.secundario)" style="display:inline-flex;align-items:center;gap:6px;font-size:0.82rem;">
                  <span [style.background]="p.primario" style="width:12px;height:12px;border-radius:50%;display:inline-block;"></span>
                  <span [style.background]="p.secundario" style="width:12px;height:12px;border-radius:50%;display:inline-block;"></span>
                  {{ p.nombre }}
                </button>
              }
            </div>
          </div>

          <div style="display:flex;gap:10px;margin-top:6px;">
            <button class="primary" type="submit" [disabled]="guardando()" style="color:#fff;">
              {{ guardando() ? 'Guardando...' : 'Guardar branding' }}
            </button>
            <button type="button" (click)="cargar()">Restablecer</button>
          </div>
        </form>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>Vista previa en tiempo real</h2>
        </div>

        <div [style.border]="'2px solid ' + colorPrimario" style="border-radius:14px;padding:20px;background:#fff;">
          <div [style.background]="colorPrimario" style="color:#fff;padding:16px 20px;border-radius:10px;display:flex;align-items:center;gap:14px;">
            @if (logoUrl) {
              <img [src]="logoUrl" alt="Logo" style="width:44px;height:44px;object-fit:contain;background:#fff;border-radius:8px;padding:4px;" />
            } @else {
              <div [style.background]="colorSecundario" style="width:44px;height:44px;border-radius:10px;display:grid;place-items:center;font-weight:800;color:#17211f;">
                {{ (nombreOrg() || 'E').slice(0, 1).toUpperCase() }}
              </div>
            }
            <div>
              <strong style="font-size:1.1rem;display:block;">{{ nombreOrg() || 'Organización activa' }}</strong>
              <small style="opacity:0.9;">{{ lema || 'Sin lema configurado' }}</small>
            </div>
          </div>

          <div [style.border]="'3px double ' + colorSecundario" style="margin-top:16px;padding:18px;border-radius:10px;text-align:center;">
            <p [style.color]="colorPrimario" style="margin:0;font-weight:800;letter-spacing:0.06em;">CERTIFICADO DE ASISTENCIA (PREVIEW PDF)</p>
            <p style="margin:6px 0 0;color:var(--muted);font-size:0.88rem;">{{ lema || 'Los certificados emitidos heredarán estos colores y lema automáticamente.' }}</p>
            <span [style.background]="colorSecundario" style="display:inline-block;margin-top:12px;padding:4px 12px;border-radius:999px;font-size:0.78rem;font-weight:800;color:#17211f;">
              Sello verificable con QR
            </span>
          </div>
        </div>
      </section>
    </div>
  `,
})
export class BrandingOrganizacionComponent implements OnInit {
  private readonly orgService = inject(OrganizacionesService);
  private readonly branding = inject(BrandingService);
  private readonly toast = inject(ToastService);

  readonly nombreOrg = signal('');
  readonly guardando = signal(false);

  logoUrl = '';
  lema = '';
  colorPrimario = '#0b6656';
  colorSecundario = '#d79b24';

  readonly paletas = [
    { nombre: 'Bosque (Base)', primario: '#0b6656', secundario: '#d79b24' },
    { nombre: 'Índigo Tech', primario: '#1d4ed8', secundario: '#06b6d4' },
    { nombre: 'Púrpura Live', primario: '#5b21b6', secundario: '#f59e0b' },
    { nombre: 'Terracota Cultura', primario: '#9a3412', secundario: '#eab308' },
    { nombre: 'Grafito Ejecutivo', primario: '#1e293b', secundario: '#10b981' },
  ];

  ngOnInit() {
    this.cargar();
  }

  cargar() {
    this.orgService.obtenerBranding().subscribe({
      next: (org) => {
        this.nombreOrg.set(org.nombre);
        this.logoUrl = org.logoUrl ?? '';
        this.lema = org.lema ?? '';
        this.colorPrimario = org.colorPrimario ?? '#0b6656';
        this.colorSecundario = org.colorSecundario ?? '#d79b24';
        this.branding.aplicar(org);
      },
      error: (err) => this.toast.error(obtenerMensajeError(err, 'No se pudo cargar el branding')),
    });
  }

  aplicarPaleta(primario: string, secundario: string) {
    this.colorPrimario = primario;
    this.colorSecundario = secundario;
    this.previsualizar();
  }

  previsualizar() {
    const actual = this.branding.organizacionActiva();
    if (!actual) return;
    this.branding.aplicar({
      ...actual,
      logoUrl: this.logoUrl || null,
      lema: this.lema || null,
      colorPrimario: this.colorPrimario,
      colorSecundario: this.colorSecundario,
    });
  }

  guardar() {
    this.guardando.set(true);
    this.orgService
      .actualizarBranding({
        logoUrl: this.logoUrl.trim() || null,
        colorPrimario: this.colorPrimario.trim(),
        colorSecundario: this.colorSecundario.trim(),
        lema: this.lema.trim() || null,
      })
      .subscribe({
        next: (org) => {
          this.branding.aplicar(org);
          this.toast.exito('Branding actualizado y aplicado a la organización.');
          this.guardando.set(false);
        },
        error: (err) => {
          this.toast.error(obtenerMensajeError(err, 'No fue posible guardar el branding'));
          this.guardando.set(false);
        },
      });
  }
}

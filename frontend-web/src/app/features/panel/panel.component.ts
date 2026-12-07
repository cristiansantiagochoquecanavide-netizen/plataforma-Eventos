import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { catchError, EMPTY, Observable, of, switchMap } from 'rxjs';
import { BrandingService } from '../../core/branding.service';
import { AlertaPush, RepechajeApiService } from '../../core/repechaje-api.service';
import { SesionService } from '../../core/sesion.service';
import { UiPrivilegeVisibleDirective } from '../../core/ui-privilege.directive';
import { UiPrivilegesService } from '../../core/ui-privileges.service';
import { OrganizacionesService } from '../organizaciones/servicios/organizaciones.service';
import { Organizacion } from '../organizaciones/modelos/organizacion.modelo';

@Component({
  selector: 'app-panel',
  imports: [DatePipe, FormsModule, RouterLink, RouterLinkActive, RouterOutlet, UiPrivilegeVisibleDirective],
  templateUrl: './panel.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PanelComponent implements OnInit, OnDestroy {
  private readonly repechajeApi = inject(RepechajeApiService);
  private pollingAlertas?: ReturnType<typeof setInterval>;

  organizaciones: Organizacion[] = [];
  readonly alertas = signal<AlertaPush[]>([]);
  readonly bandejaAbierta = signal(false);
  readonly noLeidas = computed(() => this.alertas().filter((a) => !a.leida).length);

  constructor(
    readonly sesion: SesionService,
    readonly branding: BrandingService,
    private readonly organizacionesService: OrganizacionesService,
    private readonly router: Router,
    private readonly uiPrivileges: UiPrivilegesService,
  ) {}

  ngOnInit() {
    this.organizacionesService.listarMias().subscribe({
      next: (organizaciones) => {
        this.organizaciones = organizaciones;
        this.uiPrivileges.clear();

        const guardada = this.sesion.organizacionActivaId();
        const valida = organizaciones.find((organizacion) => organizacion.id === guardada) ?? organizaciones[0];

        if (valida) {
          this.activarOrganizacion(valida.id, false).subscribe();
          return;
        }

        this.limpiarOrganizacionActiva();
      },
      error: () => this.uiPrivileges.clear(),
    });
  }

  seleccionarOrganizacion(id: number) {
    if (!this.organizaciones.some((organizacion) => organizacion.id === id)) return;
    if (id === this.sesion.organizacionActivaId()) return;

    this.activarOrganizacion(id, true).subscribe({
      next: () => this.router.navigateByUrl('/perfil'),
    });
  }

  cerrarSesion() {
    clearInterval(this.pollingAlertas);
    this.branding.limpiar();
    this.uiPrivileges.clear();
    this.sesion.cerrar();
  }

  ngOnDestroy() {
    clearInterval(this.pollingAlertas);
  }

  alternarBandejaAlertas() {
    const abrir = !this.bandejaAbierta();
    this.bandejaAbierta.set(abrir);
    if (abrir) this.cargarAlertas();
  }

  cargarAlertas() {
    if (!this.sesion.organizacionActivaId()) return;
    this.repechajeApi.listarMisAlertasPush(false).subscribe({
      next: (lista) => this.alertas.set(lista),
      error: () => {},
    });
  }

  marcarAlertaLeida(alerta: AlertaPush) {
    if (alerta.leida) return;
    this.repechajeApi.marcarAlertaPushLeida(alerta.id).subscribe({
      next: () => this.cargarAlertas(),
      error: () => {},
    });
  }

  marcarTodasLeidas() {
    this.repechajeApi.marcarTodasAlertasPushLeidas().subscribe({
      next: () => this.cargarAlertas(),
      error: () => {},
    });
  }

  private activarOrganizacion(id: number, clearPolicy: boolean): Observable<void> {
    if (clearPolicy) this.uiPrivileges.clear();
    const org = this.organizaciones.find((o) => o.id === id) ?? null;
    this.branding.aplicar(org);

    return this.sesion.seleccionarOrganizacion(id).pipe(
      switchMap(() =>
        this.uiPrivileges.loadForOrganization(id).pipe(
          catchError(() => {
            this.uiPrivileges.clear();
            return of(undefined);
          }),
        ),
      ),
      switchMap(() => {
        this.cargarAlertas();
        clearInterval(this.pollingAlertas);
        this.pollingAlertas = setInterval(() => this.cargarAlertas(), 30000);
        return of(undefined);
      }),
      catchError(() => {
        this.uiPrivileges.clear();
        return EMPTY;
      }),
    );
  }

  private limpiarOrganizacionActiva() {
    this.sesion.organizacionActivaId.set(null);
    localStorage.removeItem('plataforma-eventos.organizacion-activa');
    this.uiPrivileges.clear();
  }
}

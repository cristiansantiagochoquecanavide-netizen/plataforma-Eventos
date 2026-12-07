import { Injectable, signal } from '@angular/core';
import { Organizacion } from '../features/organizaciones/modelos/organizacion.modelo';

@Injectable({ providedIn: 'root' })
export class BrandingService {
  readonly organizacionActiva = signal<Organizacion | null>(null);

  aplicar(org: Organizacion | null) {
    this.organizacionActiva.set(org);
    const root = document.documentElement;
    const primario = org?.colorPrimario && /^#[0-9a-fA-F]{6}$/.test(org.colorPrimario)
      ? org.colorPrimario
      : '#0b6656';
    const secundario = org?.colorSecundario && /^#[0-9a-fA-F]{6}$/.test(org.colorSecundario)
      ? org.colorSecundario
      : '#d79b24';

    root.style.setProperty('--brand', primario);
    root.style.setProperty('--brand-strong', this.oscurecer(primario, 0.24));
    root.style.setProperty('--brand-soft', this.aclarar(primario, 0.86));
    root.style.setProperty('--amber', secundario);
  }

  limpiar() {
    this.aplicar(null);
  }

  private oscurecer(hex: string, factor: number): string {
    const [r, g, b] = this.hexARgb(hex);
    return this.rgbAHex(
      Math.round(r * (1 - factor)),
      Math.round(g * (1 - factor)),
      Math.round(b * (1 - factor)),
    );
  }

  private aclarar(hex: string, factor: number): string {
    const [r, g, b] = this.hexARgb(hex);
    return this.rgbAHex(
      Math.round(r + (255 - r) * factor),
      Math.round(g + (255 - g) * factor),
      Math.round(b + (255 - b) * factor),
    );
  }

  private hexARgb(hex: string): [number, number, number] {
    const h = hex.replace('#', '');
    return [
      parseInt(h.substring(0, 2), 16),
      parseInt(h.substring(2, 4), 16),
      parseInt(h.substring(4, 6), 16),
    ];
  }

  private rgbAHex(r: number, g: number, b: number): string {
    const c = (n: number) => Math.max(0, Math.min(255, n)).toString(16).padStart(2, '0');
    return `#${c(r)}${c(g)}${c(b)}`;
  }
}

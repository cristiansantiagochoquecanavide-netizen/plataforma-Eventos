package com.plataformaeventos.organizaciones.modelo;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name = "organizacion")
public class Organizacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_organizacion") private Long id;
    @Column(nullable = false, length = 150) private String nombre;
    @Column(nullable = false, unique = true, length = 100) private String slug;
    @Column(nullable = false, length = 20) private String estado = "ACTIVA";
    @Column(name = "logo_url", length = 500) private String logoUrl;
    @Column(name = "color_primario", nullable = false, length = 20) private String colorPrimario = "#0b6656";
    @Column(name = "color_secundario", nullable = false, length = 20) private String colorSecundario = "#d79b24";
    @Column(length = 200) private String lema;
    @Column(name = "fecha_creacion", nullable = false) private OffsetDateTime fechaCreacion;
    protected Organizacion() {}
    public Organizacion(String nombre, String slug) { this.nombre = nombre; this.slug = slug; }
    @PrePersist void fechas() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (colorPrimario == null || colorPrimario.isBlank()) colorPrimario = "#0b6656";
        if (colorSecundario == null || colorSecundario.isBlank()) colorSecundario = "#d79b24";
    }
    public Long getId() { return id; } public String getNombre() { return nombre; } public String getSlug() { return slug; } public String getEstado() { return estado; }
    public String getLogoUrl() { return logoUrl; }
    public String getColorPrimario() { return colorPrimario != null && !colorPrimario.isBlank() ? colorPrimario : "#0b6656"; }
    public String getColorSecundario() { return colorSecundario != null && !colorSecundario.isBlank() ? colorSecundario : "#d79b24"; }
    public String getLema() { return lema; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
    public void actualizarBranding(String logoUrl, String colorPrimario, String colorSecundario, String lema) {
        this.logoUrl = logoUrl == null || logoUrl.isBlank() ? null : logoUrl.trim();
        this.colorPrimario = validarColorHex(colorPrimario, "#0b6656");
        this.colorSecundario = validarColorHex(colorSecundario, "#d79b24");
        this.lema = lema == null || lema.isBlank() ? null : lema.trim();
    }
    private String validarColorHex(String valor, String porDefecto) {
        if (valor == null || valor.isBlank()) return porDefecto;
        String limpio = valor.trim();
        if (!limpio.matches("^#[0-9a-fA-F]{6}$")) {
            throw new IllegalArgumentException("El color debe tener formato hexadecimal #RRGGBB");
        }
        return limpio.toLowerCase();
    }
    public void actualizarEstado(String estado) {
        if (!"ACTIVA".equals(estado) && !"INACTIVA".equals(estado)) {
            throw new IllegalArgumentException("El estado de organizacion debe ser ACTIVA o INACTIVA");
        }
        this.estado = estado;
    }
}

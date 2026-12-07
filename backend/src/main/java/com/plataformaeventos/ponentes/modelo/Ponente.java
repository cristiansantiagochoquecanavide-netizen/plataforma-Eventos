package com.plataformaeventos.ponentes.modelo;

import com.plataformaeventos.organizaciones.modelo.Organizacion;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "ponente")
public class Ponente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ponente")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Column(length = 120)
    private String especialidad;

    @Column(length = 120)
    private String empresa;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(name = "red_social", length = 255)
    private String redSocial;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    protected Ponente() {}

    public Ponente(Organizacion organizacion, String nombreCompleto, String especialidad,
                   String empresa, String biografia, String fotoUrl, String redSocial) {
        this.organizacion = organizacion;
        this.nombreCompleto = nombreCompleto.trim();
        this.especialidad = limpiar(especialidad);
        this.empresa = limpiar(empresa);
        this.biografia = limpiar(biografia);
        this.fotoUrl = limpiar(fotoUrl);
        this.redSocial = limpiar(redSocial);
        this.activo = true;
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }

    public void actualizar(String nombreCompleto, String especialidad, String empresa,
                           String biografia, String fotoUrl, String redSocial, Boolean activo) {
        this.nombreCompleto = nombreCompleto.trim();
        this.especialidad = limpiar(especialidad);
        this.empresa = limpiar(empresa);
        this.biografia = limpiar(biografia);
        this.fotoUrl = limpiar(fotoUrl);
        this.redSocial = limpiar(redSocial);
        if (activo != null) this.activo = activo;
    }

    public void desactivar() { this.activo = false; }

    private String limpiar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getEspecialidad() { return especialidad; }
    public String getEmpresa() { return empresa; }
    public String getBiografia() { return biografia; }
    public String getFotoUrl() { return fotoUrl; }
    public String getRedSocial() { return redSocial; }
    public boolean isActivo() { return activo; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
}

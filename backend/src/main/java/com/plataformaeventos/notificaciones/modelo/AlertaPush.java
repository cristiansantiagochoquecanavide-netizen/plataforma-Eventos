package com.plataformaeventos.notificaciones.modelo;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "alerta_movil_push")
public class AlertaPush {

    public enum TipoAlertaPush {
        APERTURA_PUERTAS,
        CAMBIO_HORARIO,
        CONFIRMACION_ENTRADA,
        RECORDATORIO,
        LISTA_ESPERA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoAlertaPush tipo;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    @Column(nullable = false)
    private boolean leida = false;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    @Column(name = "fecha_lectura")
    private OffsetDateTime fechaLectura;

    protected AlertaPush() {}

    public AlertaPush(Organizacion organizacion, Evento evento, Usuario usuario,
                      TipoAlertaPush tipo, String titulo, String mensaje) {
        this.organizacion = organizacion;
        this.evento = evento;
        this.usuario = usuario;
        this.tipo = tipo;
        this.titulo = titulo.trim().substring(0, Math.min(160, titulo.trim().length()));
        this.mensaje = mensaje.trim();
        this.leida = false;
        this.fechaCreacion = OffsetDateTime.now();
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }

    public void marcarLeida() {
        if (!this.leida) {
            this.leida = true;
            this.fechaLectura = OffsetDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public Evento getEvento() { return evento; }
    public Usuario getUsuario() { return usuario; }
    public TipoAlertaPush getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getMensaje() { return mensaje; }
    public boolean isLeida() { return leida; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
    public OffsetDateTime getFechaLectura() { return fechaLectura; }
}

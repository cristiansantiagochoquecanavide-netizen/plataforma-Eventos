package com.plataformaeventos.listaespera.modelo;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.modelo.TipoEntrada;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lista_espera")
public class ListaEspera {

    public enum EstadoListaEspera { EN_ESPERA, PROMOVIDO, CANCELADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lista_espera")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_participante", nullable = false)
    private Usuario participante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_entrada")
    private TipoEntrada tipoEntrada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoListaEspera estado = EstadoListaEspera.EN_ESPERA;

    @Column(name = "fecha_registro", nullable = false)
    private OffsetDateTime fechaRegistro;

    @Column(name = "fecha_promocion")
    private OffsetDateTime fechaPromocion;

    protected ListaEspera() {}

    public ListaEspera(Organizacion organizacion, Evento evento, Usuario participante, TipoEntrada tipoEntrada) {
        this.organizacion = organizacion;
        this.evento = evento;
        this.participante = participante;
        this.tipoEntrada = tipoEntrada;
        this.estado = EstadoListaEspera.EN_ESPERA;
        this.fechaRegistro = OffsetDateTime.now();
    }

    @PrePersist
    void prePersist() {
        if (fechaRegistro == null) fechaRegistro = OffsetDateTime.now();
        if (estado == null) estado = EstadoListaEspera.EN_ESPERA;
    }

    public void reactivar(TipoEntrada tipoEntrada) {
        this.tipoEntrada = tipoEntrada;
        this.estado = EstadoListaEspera.EN_ESPERA;
        this.fechaRegistro = OffsetDateTime.now();
        this.fechaPromocion = null;
    }

    public void marcarPromovido() {
        this.estado = EstadoListaEspera.PROMOVIDO;
        this.fechaPromocion = OffsetDateTime.now();
    }

    public void cancelar() {
        this.estado = EstadoListaEspera.CANCELADO;
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public Evento getEvento() { return evento; }
    public Usuario getParticipante() { return participante; }
    public TipoEntrada getTipoEntrada() { return tipoEntrada; }
    public EstadoListaEspera getEstado() { return estado; }
    public OffsetDateTime getFechaRegistro() { return fechaRegistro; }
    public OffsetDateTime getFechaPromocion() { return fechaPromocion; }
}

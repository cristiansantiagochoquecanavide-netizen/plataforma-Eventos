package com.plataformaeventos.ponentes.modelo;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import jakarta.persistence.*;

@Entity
@Table(name = "evento_ponente")
public class EventoPonente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento_ponente")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ponente", nullable = false)
    private Ponente ponente;

    @Column(name = "tema_charla", length = 200)
    private String temaCharla;

    @Column(name = "orden_aparicion", nullable = false)
    private int ordenAparicion = 1;

    protected EventoPonente() {}

    public EventoPonente(Organizacion organizacion, Evento evento, Ponente ponente, String temaCharla, int ordenAparicion) {
        this.organizacion = organizacion;
        this.evento = evento;
        this.ponente = ponente;
        this.temaCharla = temaCharla == null || temaCharla.isBlank() ? null : temaCharla.trim();
        this.ordenAparicion = Math.max(1, ordenAparicion);
    }

    public void actualizarAsignacion(String temaCharla, int ordenAparicion) {
        this.temaCharla = temaCharla == null || temaCharla.isBlank() ? null : temaCharla.trim();
        this.ordenAparicion = Math.max(1, ordenAparicion);
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public Evento getEvento() { return evento; }
    public Ponente getPonente() { return ponente; }
    public String getTemaCharla() { return temaCharla; }
    public int getOrdenAparicion() { return ordenAparicion; }
}

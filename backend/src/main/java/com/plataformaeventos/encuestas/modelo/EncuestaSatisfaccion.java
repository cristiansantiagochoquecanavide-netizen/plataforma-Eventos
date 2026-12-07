package com.plataformaeventos.encuestas.modelo;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "encuesta_satisfaccion")
public class EncuestaSatisfaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_encuesta")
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

    @Column(nullable = false)
    private int calificacion;

    @Column
    private Integer nps;

    @Column(columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    protected EncuestaSatisfaccion() {}

    public EncuestaSatisfaccion(Organizacion organizacion, Evento evento, Usuario participante,
                                int calificacion, Integer nps, String comentario) {
        this.organizacion = organizacion;
        this.evento = evento;
        this.participante = participante;
        actualizar(calificacion, nps, comentario);
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }

    public void actualizar(int calificacion, Integer nps, String comentario) {
        if (calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("La calificacion debe estar entre 1 y 5 estrellas");
        }
        if (nps != null && (nps < 0 || nps > 10)) {
            throw new IllegalArgumentException("El puntaje NPS debe estar entre 0 y 10");
        }
        this.calificacion = calificacion;
        this.nps = nps;
        this.comentario = comentario == null || comentario.isBlank() ? null : comentario.trim();
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public Evento getEvento() { return evento; }
    public Usuario getParticipante() { return participante; }
    public int getCalificacion() { return calificacion; }
    public Integer getNps() { return nps; }
    public String getComentario() { return comentario; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
}

package com.plataformaeventos.encuestas.dto;

import com.plataformaeventos.encuestas.modelo.EncuestaSatisfaccion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public final class EncuestaDtos {
    private EncuestaDtos() {}

    public record EnviarEncuestaSolicitud(
            @Min(value = 1, message = "La calificacion minima es 1")
            @Max(value = 5, message = "La calificacion maxima es 5")
            int calificacion,
            @Min(value = 0)
            @Max(value = 10)
            Integer nps,
            @Size(max = 1500, message = "El comentario no puede superar 1500 caracteres")
            String comentario
    ) {}

    public record EncuestaRespuesta(
            Long id,
            Long idEvento,
            String nombreEvento,
            Long idParticipante,
            String nombreParticipante,
            int calificacion,
            Integer nps,
            String comentario,
            OffsetDateTime fechaCreacion
    ) {
        public static EncuestaRespuesta desde(EncuestaSatisfaccion e) {
            return new EncuestaRespuesta(
                    e.getId(),
                    e.getEvento().getId(),
                    e.getEvento().getNombre(),
                    e.getParticipante().getId(),
                    e.getParticipante().getNombres() + " " + e.getParticipante().getApellidos(),
                    e.getCalificacion(),
                    e.getNps(),
                    e.getComentario(),
                    e.getFechaCreacion()
            );
        }
    }

    public record ResumenEncuestasRespuesta(
            Long idEvento,
            String nombreEvento,
            long totalRespuestas,
            double promedioCalificacion,
            Double promedioNps,
            Map<Integer, Long> distribucionEstrellas,
            List<EncuestaRespuesta> respuestas
    ) {}

    public record AnalisisIaEncuestasRespuesta(
            String sentimientoGeneral,
            String resumenEjecutivo,
            List<String> puntosFuertes,
            List<String> oportunidadesMejora,
            String origenAnalisis
    ) {}
}

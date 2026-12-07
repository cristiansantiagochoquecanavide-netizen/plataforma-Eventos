package com.plataformaeventos.ponentes.dto;

import com.plataformaeventos.ponentes.modelo.EventoPonente;
import com.plataformaeventos.ponentes.modelo.Ponente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class PonenteDtos {
    private PonenteDtos() {}

    public record GuardarPonenteSolicitud(
            @NotBlank(message = "El nombre completo es obligatorio")
            @Size(max = 150)
            String nombreCompleto,
            @Size(max = 120)
            String especialidad,
            @Size(max = 120)
            String empresa,
            String biografia,
            @Size(max = 500)
            String fotoUrl,
            @Size(max = 255)
            String redSocial,
            Boolean activo
    ) {}

    public record AsignarPonenteEventoSolicitud(
            @NotNull(message = "El ponente es obligatorio")
            Long idPonente,
            @Size(max = 200)
            String temaCharla,
            Integer ordenAparicion
    ) {}

    public record PonenteRespuesta(
            Long id,
            String nombreCompleto,
            String especialidad,
            String empresa,
            String biografia,
            String fotoUrl,
            String redSocial,
            boolean activo
    ) {
        public static PonenteRespuesta desde(Ponente p) {
            return new PonenteRespuesta(
                    p.getId(), p.getNombreCompleto(), p.getEspecialidad(), p.getEmpresa(),
                    p.getBiografia(), p.getFotoUrl(), p.getRedSocial(), p.isActivo()
            );
        }
    }

    public record PonenteEventoRespuesta(
            Long idAsignacion,
            Long idEvento,
            Long idPonente,
            String nombreCompleto,
            String especialidad,
            String empresa,
            String biografia,
            String fotoUrl,
            String redSocial,
            String temaCharla,
            int ordenAparicion
    ) {
        public static PonenteEventoRespuesta desde(EventoPonente ep) {
            Ponente p = ep.getPonente();
            return new PonenteEventoRespuesta(
                    ep.getId(), ep.getEvento().getId(), p.getId(), p.getNombreCompleto(),
                    p.getEspecialidad(), p.getEmpresa(), p.getBiografia(),
                    p.getFotoUrl(), p.getRedSocial(), ep.getTemaCharla(), ep.getOrdenAparicion()
            );
        }
    }
}

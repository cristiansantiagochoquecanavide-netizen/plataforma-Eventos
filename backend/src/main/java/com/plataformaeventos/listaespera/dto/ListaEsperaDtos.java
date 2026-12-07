package com.plataformaeventos.listaespera.dto;

import com.plataformaeventos.listaespera.modelo.ListaEspera;
import java.time.OffsetDateTime;
import java.util.List;

public final class ListaEsperaDtos {
    private ListaEsperaDtos() {}

    public record EntradaListaEsperaRespuesta(
            Long id,
            Long idEvento,
            String nombreEvento,
            Long idParticipante,
            String nombreParticipante,
            String correoParticipante,
            Long idTipoEntrada,
            String nombreTipoEntrada,
            String estado,
            Integer posicion,
            OffsetDateTime fechaRegistro,
            OffsetDateTime fechaPromocion
    ) {
        public static EntradaListaEsperaRespuesta desde(ListaEspera l, Integer posicion) {
            return new EntradaListaEsperaRespuesta(
                    l.getId(),
                    l.getEvento().getId(),
                    l.getEvento().getNombre(),
                    l.getParticipante().getId(),
                    l.getParticipante().getNombres() + " " + l.getParticipante().getApellidos(),
                    l.getParticipante().getCorreo(),
                    l.getTipoEntrada() != null ? l.getTipoEntrada().getId() : null,
                    l.getTipoEntrada() != null ? l.getTipoEntrada().getNombre() : null,
                    l.getEstado().name(),
                    posicion,
                    l.getFechaRegistro(),
                    l.getFechaPromocion()
            );
        }
    }

    public record ResumenListaEsperaRespuesta(
            Long idEvento,
            String nombreEvento,
            Integer aforoMaximo,
            long inscritosConfirmados,
            long enEspera,
            long promovidos,
            long cancelados,
            List<EntradaListaEsperaRespuesta> cola
    ) {}
}

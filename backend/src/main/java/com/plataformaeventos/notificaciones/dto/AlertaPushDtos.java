package com.plataformaeventos.notificaciones.dto;

import com.plataformaeventos.notificaciones.modelo.AlertaPush;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class AlertaPushDtos {
    private AlertaPushDtos() {}

    public record DifundirAlertaPushSolicitud(
            @NotNull(message = "El tipo de alerta es obligatorio")
            AlertaPush.TipoAlertaPush tipo,
            @Size(max = 160)
            String titulo,
            @Size(max = 2000)
            String mensaje
    ) {}

    public record AlertaPushRespuesta(
            Long id,
            Long idEvento,
            String nombreEvento,
            String tipo,
            String titulo,
            String mensaje,
            boolean leida,
            OffsetDateTime fechaCreacion,
            OffsetDateTime fechaLectura
    ) {
        public static AlertaPushRespuesta desde(AlertaPush a) {
            return new AlertaPushRespuesta(
                    a.getId(),
                    a.getEvento().getId(),
                    a.getEvento().getNombre(),
                    a.getTipo().name(),
                    a.getTitulo(),
                    a.getMensaje(),
                    a.isLeida(),
                    a.getFechaCreacion(),
                    a.getFechaLectura()
            );
        }
    }

    public record DifusionPushRespuesta(
            Long idEvento,
            String tipo,
            int destinatariosNotificados,
            String titulo
    ) {}
}

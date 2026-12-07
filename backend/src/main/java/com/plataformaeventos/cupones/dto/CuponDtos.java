package com.plataformaeventos.cupones.dto;

import com.plataformaeventos.cupones.modelo.CuponDescuento;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class CuponDtos {
    private CuponDtos() {}

    public record GuardarCuponSolicitud(
            Long idEvento,
            @NotBlank(message = "El codigo es obligatorio")
            @Size(max = 40)
            String codigo,
            @Size(max = 255)
            String descripcion,
            @NotNull(message = "El tipo de descuento es obligatorio")
            CuponDescuento.TipoDescuento tipoDescuento,
            @NotNull(message = "El valor es obligatorio")
            @DecimalMin(value = "0.01", message = "El valor debe ser mayor a 0")
            BigDecimal valor,
            @Min(value = 1, message = "El cupo maximo debe ser al menos 1")
            Integer cupoMaximo,
            OffsetDateTime fechaExpiracion,
            Boolean activo
    ) {}

    public record ValidarCuponSolicitud(
            @NotNull Long idEvento,
            Long idTipoEntrada,
            @NotBlank String codigo
    ) {}

    public record CuponRespuesta(
            Long id,
            Long idEvento,
            String nombreEvento,
            String codigo,
            String descripcion,
            String tipoDescuento,
            BigDecimal valor,
            Integer cupoMaximo,
            int usosActuales,
            OffsetDateTime fechaExpiracion,
            boolean activo,
            boolean expirado,
            boolean agotado
    ) {
        public static CuponRespuesta desde(CuponDescuento c) {
            boolean expirado = c.getFechaExpiracion() != null && c.getFechaExpiracion().isBefore(OffsetDateTime.now());
            boolean agotado = c.getCupoMaximo() != null && c.getUsosActuales() >= c.getCupoMaximo();
            return new CuponRespuesta(
                    c.getId(),
                    c.getEvento() != null ? c.getEvento().getId() : null,
                    c.getEvento() != null ? c.getEvento().getNombre() : "Todos los eventos",
                    c.getCodigo(),
                    c.getDescripcion(),
                    c.getTipoDescuento().name(),
                    c.getValor(),
                    c.getCupoMaximo(),
                    c.getUsosActuales(),
                    c.getFechaExpiracion(),
                    c.isActivo(),
                    expirado,
                    agotado
            );
        }
    }

    public record ValidacionCuponRespuesta(
            boolean valido,
            String mensaje,
            String codigo,
            String tipoDescuento,
            BigDecimal valorDescuento,
            BigDecimal precioOriginal,
            BigDecimal descuentoAplicado,
            BigDecimal precioFinal
    ) {}
}

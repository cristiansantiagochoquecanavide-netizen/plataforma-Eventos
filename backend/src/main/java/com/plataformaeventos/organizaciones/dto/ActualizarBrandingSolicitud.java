package com.plataformaeventos.organizaciones.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarBrandingSolicitud(
        @Size(max = 500, message = "La URL del logo no puede superar 500 caracteres")
        String logoUrl,
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "El color primario debe ser hexadecimal (#RRGGBB)")
        String colorPrimario,
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "El color secundario debe ser hexadecimal (#RRGGBB)")
        String colorSecundario,
        @Size(max = 200, message = "El lema no puede superar 200 caracteres")
        String lema
) {}

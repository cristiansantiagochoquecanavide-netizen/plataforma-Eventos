package com.plataformaeventos.organizaciones.dto;

import com.plataformaeventos.organizaciones.modelo.Organizacion;

public record OrganizacionRespuesta(
        Long id,
        String nombre,
        String slug,
        String estado,
        String logoUrl,
        String colorPrimario,
        String colorSecundario,
        String lema
) {
    public OrganizacionRespuesta(Long id, String nombre, String slug, String estado) {
        this(id, nombre, slug, estado, null, "#0b6656", "#d79b24", null);
    }

    public static OrganizacionRespuesta desde(Organizacion organizacion) {
        return new OrganizacionRespuesta(
                organizacion.getId(),
                organizacion.getNombre(),
                organizacion.getSlug(),
                organizacion.getEstado(),
                organizacion.getLogoUrl(),
                organizacion.getColorPrimario(),
                organizacion.getColorSecundario(),
                organizacion.getLema()
        );
    }
}

package com.plataformaeventos.listaespera.controlador;

import com.plataformaeventos.listaespera.dto.ListaEsperaDtos.*;
import com.plataformaeventos.listaespera.servicio.ListaEsperaService;
import com.plataformaeventos.organizaciones.servicio.ContextoOrganizacion;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lista-espera")
@Tag(name = "Lista de Espera", description = "Gestion de cola de espera (Waitlist) y promocion automatica")
@SecurityRequirement(name = "bearerAuth")
public class ListaEsperaController {

    private final ListaEsperaService listaEsperaService;
    private final ContextoOrganizacion contextoOrganizacion;

    public ListaEsperaController(ListaEsperaService listaEsperaService, ContextoOrganizacion contextoOrganizacion) {
        this.listaEsperaService = listaEsperaService;
        this.contextoOrganizacion = contextoOrganizacion;
    }

    @PostMapping("/eventos/{idEvento}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'INSCRIPCION_CREAR')")
    public ResponseEntity<EntradaListaEsperaRespuesta> unirse(
            @PathVariable Long idEvento,
            @RequestParam(required = false) Long idTipoEntrada,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listaEsperaService.unirse(idEvento, idTipoEntrada, auth.getName(), contextoOrganizacion.resolver(auth, request)));
    }

    @GetMapping("/mis-solicitudes")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'INSCRIPCION_VER_PROPIAS')")
    public ResponseEntity<List<EntradaListaEsperaRespuesta>> misSolicitudes(Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(listaEsperaService.listarMisSolicitudes(auth.getName(), contextoOrganizacion.resolver(auth, request)));
    }

    @GetMapping("/eventos/{idEvento}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<ResumenListaEsperaRespuesta> consultarPorEvento(
            @PathVariable Long idEvento,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(listaEsperaService.consultarPorEvento(idEvento, contextoOrganizacion.resolver(auth, request)));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'INSCRIPCION_CANCELAR') or @contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<EntradaListaEsperaRespuesta> cancelar(
            @PathVariable Long id,
            Authentication auth, HttpServletRequest request) {
        boolean esGestor = contextoOrganizacion.esAdministrador(auth, request)
                || contextoOrganizacion.tieneAutoridad(auth, request, "EVENTO_EDITAR");
        return ResponseEntity.ok(listaEsperaService.cancelar(id, auth.getName(), esGestor, contextoOrganizacion.resolver(auth, request)));
    }

    @PostMapping("/{id}/promover")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<EntradaListaEsperaRespuesta> promover(
            @PathVariable Long id,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(listaEsperaService.promoverManualmente(id, contextoOrganizacion.resolver(auth, request)));
    }
}

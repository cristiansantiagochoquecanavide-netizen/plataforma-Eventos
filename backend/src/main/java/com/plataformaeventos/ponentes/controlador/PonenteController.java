package com.plataformaeventos.ponentes.controlador;

import com.plataformaeventos.organizaciones.servicio.ContextoOrganizacion;
import com.plataformaeventos.ponentes.dto.PonenteDtos.*;
import com.plataformaeventos.ponentes.servicio.PonenteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ponentes")
@Tag(name = "Ponentes", description = "Gestion de ponentes/speakers y asignacion a eventos")
@SecurityRequirement(name = "bearerAuth")
public class PonenteController {

    private final PonenteService ponenteService;
    private final ContextoOrganizacion contextoOrganizacion;

    public PonenteController(PonenteService ponenteService, ContextoOrganizacion contextoOrganizacion) {
        this.ponenteService = ponenteService;
        this.contextoOrganizacion = contextoOrganizacion;
    }

    @GetMapping
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_VER')")
    public ResponseEntity<List<PonenteRespuesta>> listar(
            @RequestParam(defaultValue = "false") boolean soloActivos,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(ponenteService.listar(contextoOrganizacion.resolver(auth, request), soloActivos));
    }

    @PostMapping
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_CREAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<PonenteRespuesta> crear(
            @Valid @RequestBody GuardarPonenteSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ponenteService.crear(req, contextoOrganizacion.resolver(auth, request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<PonenteRespuesta> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody GuardarPonenteSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(ponenteService.actualizar(id, req, contextoOrganizacion.resolver(auth, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            Authentication auth, HttpServletRequest request) {
        ponenteService.eliminar(id, contextoOrganizacion.resolver(auth, request));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/eventos/{idEvento}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_VER')")
    public ResponseEntity<List<PonenteEventoRespuesta>> listarPorEvento(
            @PathVariable Long idEvento,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(ponenteService.listarPorEvento(idEvento, contextoOrganizacion.resolver(auth, request)));
    }

    @PostMapping("/eventos/{idEvento}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<PonenteEventoRespuesta> asignarAEvento(
            @PathVariable Long idEvento,
            @Valid @RequestBody AsignarPonenteEventoSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ponenteService.asignarAEvento(idEvento, req, contextoOrganizacion.resolver(auth, request)));
    }

    @DeleteMapping("/eventos/{idEvento}/{idPonente}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<Void> desasignarDeEvento(
            @PathVariable Long idEvento,
            @PathVariable Long idPonente,
            Authentication auth, HttpServletRequest request) {
        ponenteService.desasignarDeEvento(idEvento, idPonente, contextoOrganizacion.resolver(auth, request));
        return ResponseEntity.noContent().build();
    }
}

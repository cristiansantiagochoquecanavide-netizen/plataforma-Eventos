package com.plataformaeventos.encuestas.controlador;

import com.plataformaeventos.encuestas.dto.EncuestaDtos.*;
import com.plataformaeventos.encuestas.servicio.EncuestaSatisfaccionService;
import com.plataformaeventos.organizaciones.servicio.ContextoOrganizacion;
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
@RequestMapping("/api/encuestas")
@Tag(name = "Encuestas", description = "Encuestas de satisfaccion post-evento y analisis con IA")
@SecurityRequirement(name = "bearerAuth")
public class EncuestaSatisfaccionController {

    private final EncuestaSatisfaccionService encuestaService;
    private final ContextoOrganizacion contextoOrganizacion;

    public EncuestaSatisfaccionController(EncuestaSatisfaccionService encuestaService, ContextoOrganizacion contextoOrganizacion) {
        this.encuestaService = encuestaService;
        this.contextoOrganizacion = contextoOrganizacion;
    }

    @PostMapping("/eventos/{idEvento}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'INSCRIPCION_VER_PROPIAS')")
    public ResponseEntity<EncuestaRespuesta> enviar(
            @PathVariable Long idEvento,
            @Valid @RequestBody EnviarEncuestaSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(encuestaService.enviar(idEvento, req, auth.getName(), contextoOrganizacion.resolver(auth, request)));
    }

    @GetMapping("/mis-encuestas")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'INSCRIPCION_VER_PROPIAS')")
    public ResponseEntity<List<EncuestaRespuesta>> listarMisEncuestas(Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(encuestaService.listarMisEncuestas(auth.getName(), contextoOrganizacion.resolver(auth, request)));
    }

    @GetMapping("/eventos/{idEvento}/resumen")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<ResumenEncuestasRespuesta> obtenerResumen(
            @PathVariable Long idEvento,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(encuestaService.obtenerResumen(idEvento, contextoOrganizacion.resolver(auth, request)));
    }

    @PostMapping("/eventos/{idEvento}/resumen-ia")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<AnalisisIaEncuestasRespuesta> analizarConIa(
            @PathVariable Long idEvento,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(encuestaService.analizarConIa(idEvento, contextoOrganizacion.resolver(auth, request)));
    }
}

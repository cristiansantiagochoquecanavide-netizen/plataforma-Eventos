package com.plataformaeventos.cupones.controlador;

import com.plataformaeventos.cupones.dto.CuponDtos.*;
import com.plataformaeventos.cupones.servicio.CuponDescuentoService;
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
@RequestMapping("/api/cupones")
@Tag(name = "Cupones", description = "Gestion y validacion de cupones de descuento")
@SecurityRequirement(name = "bearerAuth")
public class CuponDescuentoController {

    private final CuponDescuentoService cuponService;
    private final ContextoOrganizacion contextoOrganizacion;

    public CuponDescuentoController(CuponDescuentoService cuponService, ContextoOrganizacion contextoOrganizacion) {
        this.cuponService = cuponService;
        this.contextoOrganizacion = contextoOrganizacion;
    }

    @GetMapping
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<List<CuponRespuesta>> listar(
            @RequestParam(required = false) Long eventoId,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(cuponService.listar(contextoOrganizacion.resolver(auth, request), eventoId));
    }

    @PostMapping
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_CREAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<CuponRespuesta> crear(
            @Valid @RequestBody GuardarCuponSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cuponService.crear(req, contextoOrganizacion.resolver(auth, request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<CuponRespuesta> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody GuardarCuponSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(cuponService.actualizar(id, req, contextoOrganizacion.resolver(auth, request)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    public ResponseEntity<CuponRespuesta> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(cuponService.cambiarEstado(id, activo, contextoOrganizacion.resolver(auth, request)));
    }

    @PostMapping("/validar")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_VER')")
    public ResponseEntity<ValidacionCuponRespuesta> validar(
            @Valid @RequestBody ValidarCuponSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(cuponService.validar(req, contextoOrganizacion.resolver(auth, request)));
    }
}

package com.plataformaeventos.notificaciones.controlador;

import com.plataformaeventos.notificaciones.dto.AlertaPushDtos.*;
import com.plataformaeventos.notificaciones.servicio.AlertaPushService;
import com.plataformaeventos.notificaciones.servicio.CalendarioIcsService;
import com.plataformaeventos.organizaciones.servicio.ContextoOrganizacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Alertas Push y Calendario ICS", description = "Notificaciones push para movil/web y descarga de recordatorios .ics")
@SecurityRequirement(name = "bearerAuth")
public class AlertaPushController {

    private final AlertaPushService alertaPushService;
    private final CalendarioIcsService calendarioIcsService;
    private final ContextoOrganizacion contextoOrganizacion;

    public AlertaPushController(AlertaPushService alertaPushService,
                                CalendarioIcsService calendarioIcsService,
                                ContextoOrganizacion contextoOrganizacion) {
        this.alertaPushService = alertaPushService;
        this.calendarioIcsService = calendarioIcsService;
        this.contextoOrganizacion = contextoOrganizacion;
    }

    @GetMapping("/api/alertas-push/mias")
    @Operation(summary = "Listar alertas push propias (apertura de puertas, cambio de horario, confirmacion)")
    public ResponseEntity<List<AlertaPushRespuesta>> listarMias(
            @RequestParam(defaultValue = "false") boolean soloNoLeidas,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(alertaPushService.listarMias(
                auth.getName(), contextoOrganizacion.resolver(auth, request), soloNoLeidas));
    }

    @PatchMapping("/api/alertas-push/{idAlerta}/leer")
    @Operation(summary = "Marcar una alerta push como leida")
    public ResponseEntity<AlertaPushRespuesta> marcarLeida(
            @PathVariable Long idAlerta,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.ok(alertaPushService.marcarLeida(
                idAlerta, auth.getName(), contextoOrganizacion.resolver(auth, request)));
    }

    @PatchMapping("/api/alertas-push/leer-todas")
    @Operation(summary = "Marcar todas las alertas push propias como leidas")
    public ResponseEntity<Map<String, Integer>> marcarTodasLeidas(
            Authentication auth, HttpServletRequest request) {
        int actualizadas = alertaPushService.marcarTodasLeidas(
                auth.getName(), contextoOrganizacion.resolver(auth, request));
        return ResponseEntity.ok(Map.of("actualizadas", actualizadas));
    }

    @PostMapping("/api/alertas-push/eventos/{idEvento}/difundir")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_EDITAR') or @contextoOrganizacion.esAdministrador(authentication, #request)")
    @Operation(summary = "Enviar alerta push instantanea a los inscritos confirmados de un evento")
    public ResponseEntity<DifusionPushRespuesta> difundirAEvento(
            @PathVariable Long idEvento,
            @Valid @RequestBody DifundirAlertaPushSolicitud req,
            Authentication auth, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                alertaPushService.difundirAEvento(idEvento, req, contextoOrganizacion.resolver(auth, request)));
    }

    @GetMapping("/api/calendario/eventos/{idEvento}.ics")
    @PreAuthorize("@contextoOrganizacion.tieneAutoridad(authentication, #request, 'EVENTO_VER')")
    @Operation(summary = "Descargar archivo de calendario iCalendar (.ics) con recordatorios VALARM")
    public ResponseEntity<byte[]> descargarIcs(
            @PathVariable Long idEvento,
            Authentication auth, HttpServletRequest request) {
        String ics = calendarioIcsService.generarIcsEvento(idEvento, contextoOrganizacion.resolver(auth, request));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/calendar; charset=utf-8"));
        headers.setContentDisposition(ContentDisposition.attachment().filename("evento-" + idEvento + ".ics").build());
        return ResponseEntity.ok().headers(headers).body(ics.getBytes(StandardCharsets.UTF_8));
    }
}

package com.plataformaeventos.notificaciones.servicio;

import com.plataformaeventos.audit.servicio.OperacionAuditable;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.inscripciones.modelo.Inscripcion;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.notificaciones.dto.AlertaPushDtos.*;
import com.plataformaeventos.notificaciones.modelo.AlertaPush;
import com.plataformaeventos.notificaciones.modelo.AlertaPush.TipoAlertaPush;
import com.plataformaeventos.notificaciones.repositorio.AlertaPushRepository;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class AlertaPushService {

    private static final DateTimeFormatter FECHA_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es"));

    private final AlertaPushRepository alertaRepository;
    private final EventoRepository eventoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;

    public AlertaPushService(AlertaPushRepository alertaRepository,
                             EventoRepository eventoRepository,
                             InscripcionRepository inscripcionRepository,
                             UsuarioRepository usuarioRepository) {
        this.alertaRepository = alertaRepository;
        this.eventoRepository = eventoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void emitirIndividual(Organizacion org, Evento evento, Usuario usuario,
                                 TipoAlertaPush tipo, String titulo, String mensaje) {
        if (org == null || evento == null || usuario == null) return;
        alertaRepository.save(new AlertaPush(org, evento, usuario, tipo, titulo, mensaje));
    }

    @Transactional
    @OperacionAuditable(modulo = "NOTIFICACIONES", entidad = "ALERTA_PUSH", accion = "DIFUNDIR")
    public DifusionPushRespuesta difundirAEvento(Long idEvento, DifundirAlertaPushSolicitud req, Organizacion org) {
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));

        List<Inscripcion> confirmadas = inscripcionRepository.findConfirmedByEventoAndOrganizacion(evento.getId(), org.getId());
        if (confirmadas.isEmpty()) {
            throw new IllegalStateException("El evento no tiene participantes con inscripcion confirmada para notificar");
        }

        String lugar = evento.getLugarPrincipal() != null && !evento.getLugarPrincipal().isBlank()
                ? evento.getLugarPrincipal()
                : (evento.getEspacio() != null ? evento.getEspacio().getNombre() : "Recinto del evento");
        String fecha = evento.getFechaInicio() != null ? evento.getFechaInicio().format(FECHA_FMT) : "Por confirmar";

        String titulo = (req.titulo() != null && !req.titulo().isBlank())
                ? req.titulo().trim()
                : tituloPorDefecto(req.tipo(), evento.getNombre());

        String mensaje = (req.mensaje() != null && !req.mensaje().isBlank())
                ? req.mensaje().trim()
                : mensajePorDefecto(req.tipo(), evento.getNombre(), fecha, lugar);

        for (Inscripcion ins : confirmadas) {
            alertaRepository.save(new AlertaPush(org, evento, ins.getParticipante(), req.tipo(), titulo, mensaje));
        }

        return new DifusionPushRespuesta(evento.getId(), req.tipo().name(), confirmadas.size(), titulo);
    }

    @Transactional(readOnly = true)
    public List<AlertaPushRespuesta> listarMias(String correo, Organizacion org, boolean soloNoLeidas) {
        Usuario u = buscarUsuario(correo);
        List<AlertaPush> lista = soloNoLeidas
                ? alertaRepository.findNoLeidasByUsuarioYOrganizacion(u.getId(), org.getId())
                : alertaRepository.findByUsuarioYOrganizacion(u.getId(), org.getId());
        return lista.stream().map(AlertaPushRespuesta::desde).toList();
    }

    @Transactional
    public AlertaPushRespuesta marcarLeida(Long idAlerta, String correo, Organizacion org) {
        Usuario u = buscarUsuario(correo);
        AlertaPush alerta = alertaRepository.findByIdAndUsuarioIdAndOrganizacionId(idAlerta, u.getId(), org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Alerta no encontrada"));
        alerta.marcarLeida();
        return AlertaPushRespuesta.desde(alertaRepository.save(alerta));
    }

    @Transactional
    public int marcarTodasLeidas(String correo, Organizacion org) {
        Usuario u = buscarUsuario(correo);
        return alertaRepository.marcarTodasLeidas(u.getId(), org.getId(), OffsetDateTime.now());
    }

    private String tituloPorDefecto(TipoAlertaPush tipo, String nombreEvento) {
        return switch (tipo) {
            case APERTURA_PUERTAS -> "Puertas abiertas · " + nombreEvento;
            case CAMBIO_HORARIO -> "Cambio de horario · " + nombreEvento;
            case CONFIRMACION_ENTRADA -> "Entrada confirmada · " + nombreEvento;
            case LISTA_ESPERA -> "Cupo asignado · " + nombreEvento;
            case RECORDATORIO -> "Recordatorio · " + nombreEvento;
        };
    }

    private String mensajePorDefecto(TipoAlertaPush tipo, String nombreEvento, String fecha, String lugar) {
        return switch (tipo) {
            case APERTURA_PUERTAS -> "Ya abrimos las puertas para " + nombreEvento + " en " + lugar + ". Ten listo tu codigo QR para ingresar.";
            case CAMBIO_HORARIO -> "Atencion: se actualizo el horario de " + nombreEvento + ". Nueva fecha/hora: " + fecha + " en " + lugar + ".";
            case CONFIRMACION_ENTRADA -> "Tu entrada para " + nombreEvento + " esta confirmada (" + fecha + ", " + lugar + "). Presenta tu QR en el acceso.";
            case LISTA_ESPERA -> "Se libero un cupo y fuiste promovido automaticamente a " + nombreEvento + " (" + fecha + ").";
            case RECORDATORIO -> "Te recordamos tu participacion en " + nombreEvento + " el " + fecha + " en " + lugar + ".";
        };
    }

    private Usuario buscarUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Usuario no encontrado"));
    }
}

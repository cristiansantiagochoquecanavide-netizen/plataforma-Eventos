package com.plataformaeventos.notificaciones.servicio;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.ponentes.repositorio.EventoPonenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Service
public class CalendarioIcsService {

    private static final DateTimeFormatter ICS_UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    private final EventoRepository eventoRepository;
    private final EventoPonenteRepository eventoPonenteRepository;

    public CalendarioIcsService(EventoRepository eventoRepository, EventoPonenteRepository eventoPonenteRepository) {
        this.eventoRepository = eventoRepository;
        this.eventoPonenteRepository = eventoPonenteRepository;
    }

    @Transactional(readOnly = true)
    public String generarIcsEvento(Long idEvento, Organizacion org) {
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));

        OffsetDateTime inicio = evento.getFechaInicio() != null ? evento.getFechaInicio() : OffsetDateTime.now();
        OffsetDateTime fin = evento.getFechaFin() != null && evento.getFechaFin().isAfter(inicio)
                ? evento.getFechaFin()
                : inicio.plusHours(2);

        String lugar = evento.getLugarPrincipal() != null && !evento.getLugarPrincipal().isBlank()
                ? evento.getLugarPrincipal()
                : (evento.getEspacio() != null ? evento.getEspacio().getNombre() : "Por confirmar");

        String ponentesTxt = eventoPonenteRepository.findByEventoIdAndOrganizacionIdConPonente(evento.getId(), org.getId())
                .stream()
                .map(ep -> ep.getPonente().getNombreCompleto() + (ep.getTemaCharla() != null ? " (" + ep.getTemaCharla() + ")" : ""))
                .collect(Collectors.joining(", "));

        StringBuilder desc = new StringBuilder();
        if (evento.getDescripcion() != null && !evento.getDescripcion().isBlank()) {
            desc.append(evento.getDescripcion().trim()).append("\\n");
        }
        desc.append("Organizado por: ").append(org.getNombre());
        if (!ponentesTxt.isBlank()) {
            desc.append("\\nPonentes: ").append(ponentesTxt);
        }
        desc.append("\\nRecuerda llevar tu credencial QR para el acceso.");

        String nowUtc = OffsetDateTime.now(ZoneOffset.UTC).format(ICS_UTC);
        String startUtc = inicio.withOffsetSameInstant(ZoneOffset.UTC).format(ICS_UTC);
        String endUtc = fin.withOffsetSameInstant(ZoneOffset.UTC).format(ICS_UTC);
        String uid = "evento-" + evento.getId() + "-org-" + org.getId() + "@plataformaeventos.app";

        return "BEGIN:VCALENDAR\r\n"
                + "VERSION:2.0\r\n"
                + "PRODID:-//Plataforma Gestion Eventos//Calendario ICS//ES\r\n"
                + "CALSCALE:GREGORIAN\r\n"
                + "METHOD:PUBLISH\r\n"
                + "BEGIN:VEVENT\r\n"
                + "UID:" + uid + "\r\n"
                + "DTSTAMP:" + nowUtc + "\r\n"
                + "DTSTART:" + startUtc + "\r\n"
                + "DTEND:" + endUtc + "\r\n"
                + "SUMMARY:" + escapar(evento.getNombre()) + "\r\n"
                + "DESCRIPTION:" + escapar(desc.toString()) + "\r\n"
                + "LOCATION:" + escapar(lugar) + "\r\n"
                + "STATUS:CONFIRMED\r\n"
                + "BEGIN:VALARM\r\n"
                + "ACTION:DISPLAY\r\n"
                + "TRIGGER:-PT30M\r\n"
                + "DESCRIPTION:Apertura de puertas en 30 minutos - " + escapar(evento.getNombre()) + "\r\n"
                + "END:VALARM\r\n"
                + "BEGIN:VALARM\r\n"
                + "ACTION:DISPLAY\r\n"
                + "TRIGGER:-PT120M\r\n"
                + "DESCRIPTION:Recordatorio 2 horas antes - " + escapar(evento.getNombre()) + "\r\n"
                + "END:VALARM\r\n"
                + "END:VEVENT\r\n"
                + "END:VCALENDAR\r\n";
    }

    private String escapar(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\\\\n", "\\n");
    }
}

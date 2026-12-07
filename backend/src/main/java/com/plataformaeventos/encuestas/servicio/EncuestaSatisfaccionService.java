package com.plataformaeventos.encuestas.servicio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plataformaeventos.audit.servicio.OperacionAuditable;
import com.plataformaeventos.encuestas.dto.EncuestaDtos.*;
import com.plataformaeventos.encuestas.modelo.EncuestaSatisfaccion;
import com.plataformaeventos.encuestas.repositorio.EncuestaSatisfaccionRepository;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class EncuestaSatisfaccionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EncuestaSatisfaccionService.class);

    private final EncuestaSatisfaccionRepository encuestaRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final ObjectMapper objectMapper;
    private final String servicioIaUrl;
    private final String servicioIaApiKey;

    public EncuestaSatisfaccionService(
            EncuestaSatisfaccionRepository encuestaRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            ObjectMapper objectMapper,
            @Value("${servicio.ia.url:http://servicio-ia:8000}") String servicioIaUrl,
            @Value("${servicio.ia.api-key:}") String servicioIaApiKey
    ) {
        this.encuestaRepository = encuestaRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.objectMapper = objectMapper;
        this.servicioIaUrl = servicioIaUrl;
        this.servicioIaApiKey = servicioIaApiKey;
    }

    @Transactional
    @OperacionAuditable(modulo = "ENCUESTAS", entidad = "ENCUESTA_SATISFACCION", accion = "ENVIAR")
    public EncuestaRespuesta enviar(Long idEvento, EnviarEncuestaSolicitud req, String correoUsuario, Organizacion org) {
        Usuario participante = usuarioRepository.findByCorreo(correoUsuario.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Usuario no encontrado"));
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));

        var insOpt = inscripcionRepository.findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, participante.getId(), org.getId());
        if (insOpt.isEmpty() || !insOpt.get().estaConfirmada()) {
            throw new IllegalStateException("Solo participantes inscritos en el evento pueden enviar la encuesta de satisfaccion");
        }

        EncuestaSatisfaccion encuesta = encuestaRepository
                .findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, participante.getId(), org.getId())
                .map(ex -> {
                    ex.actualizar(req.calificacion(), req.nps(), req.comentario());
                    return ex;
                })
                .orElseGet(() -> new EncuestaSatisfaccion(org, evento, participante, req.calificacion(), req.nps(), req.comentario()));

        return EncuestaRespuesta.desde(encuestaRepository.save(encuesta));
    }

    @Transactional(readOnly = true)
    public List<EncuestaRespuesta> listarMisEncuestas(String correoUsuario, Organizacion org) {
        Usuario participante = usuarioRepository.findByCorreo(correoUsuario.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Usuario no encontrado"));
        return encuestaRepository.findByParticipanteIdAndOrganizacionIdConEvento(participante.getId(), org.getId())
                .stream().map(EncuestaRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public ResumenEncuestasRespuesta obtenerResumen(Long idEvento, Organizacion org) {
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));
        List<EncuestaSatisfaccion> lista = encuestaRepository.findByEventoIdAndOrganizacionIdConDetalles(idEvento, org.getId());

        Map<Integer, Long> distribucion = new LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) distribucion.put(i, 0L);

        double suma = 0;
        double sumaNps = 0;
        long cuentaNps = 0;
        for (EncuestaSatisfaccion e : lista) {
            suma += e.getCalificacion();
            distribucion.merge(e.getCalificacion(), 1L, Long::sum);
            if (e.getNps() != null) {
                sumaNps += e.getNps();
                cuentaNps++;
            }
        }
        double promedio = lista.isEmpty() ? 0.0 : Math.round((suma / lista.size()) * 100.0) / 100.0;
        Double promedioNps = cuentaNps == 0 ? null : Math.round((sumaNps / cuentaNps) * 100.0) / 100.0;

        return new ResumenEncuestasRespuesta(
                evento.getId(),
                evento.getNombre(),
                lista.size(),
                promedio,
                promedioNps,
                distribucion,
                lista.stream().map(EncuestaRespuesta::desde).toList()
        );
    }

    @Transactional(readOnly = true)
    public AnalisisIaEncuestasRespuesta analizarConIa(Long idEvento, Organizacion org) {
        ResumenEncuestasRespuesta resumen = obtenerResumen(idEvento, org);
        if (resumen.totalRespuestas() == 0) {
            return new AnalisisIaEncuestasRespuesta(
                    "SIN_DATOS",
                    "Aun no existen respuestas de encuesta para analizar en este evento.",
                    List.of(),
                    List.of("Invitar a los asistentes a completar la encuesta de satisfaccion al finalizar el evento."),
                    "LOCAL"
            );
        }

        try {
            Map<String, Object> payload = Map.of(
                    "nombre_evento", resumen.nombreEvento(),
                    "promedio_calificacion", resumen.promedioCalificacion(),
                    "total_respuestas", resumen.totalRespuestas(),
                    "comentarios", resumen.respuestas().stream()
                            .map(r -> Map.of(
                                    "calificacion", r.calificacion(),
                                    "comentario", r.comentario() != null ? r.comentario() : ""
                            ))
                            .toList()
            );

            String endpoint = servicioIaUrl.replaceAll("/+$", "") + "/api/encuestas/analizar";
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(25))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)));

            if (servicioIaApiKey != null && !servicioIaApiKey.isBlank()) {
                reqBuilder.header("X-Internal-Service-Key", servicioIaApiKey.trim());
            }

            HttpResponse<String> response = client.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode node = objectMapper.readTree(response.body());
                return new AnalisisIaEncuestasRespuesta(
                        node.path("sentimiento_general").asText("POSITIVO"),
                        node.path("resumen_ejecutivo").asText(""),
                        leerLista(node.path("puntos_fuertes")),
                        leerLista(node.path("oportunidades_mejora")),
                        node.path("origen_analisis").asText("SERVICIO_IA")
                );
            }
            LOGGER.warn("Servicio IA devolvio HTTP {} al analizar encuestas", response.statusCode());
        } catch (Exception ex) {
            LOGGER.warn("Fallback local para analisis de encuestas: {}", ex.getMessage());
        }

        return generarFallbackLocal(resumen);
    }

    private AnalisisIaEncuestasRespuesta generarFallbackLocal(ResumenEncuestasRespuesta resumen) {
        String sentimiento = resumen.promedioCalificacion() >= 4.0 ? "POSITIVO"
                : resumen.promedioCalificacion() >= 3.0 ? "NEUTRO" : "MEJORABLE";
        long positivas = resumen.distribucionEstrellas().getOrDefault(5, 0L) + resumen.distribucionEstrellas().getOrDefault(4, 0L);
        long negativas = resumen.distribucionEstrellas().getOrDefault(1, 0L) + resumen.distribucionEstrellas().getOrDefault(2, 0L);
        String texto = String.format(
                "El evento '%s' obtuvo %.2f/5 en %d respuestas (%d valoraciones positivas y %d por mejorar).",
                resumen.nombreEvento(), resumen.promedioCalificacion(), resumen.totalRespuestas(), positivas, negativas
        );
        return new AnalisisIaEncuestasRespuesta(
                sentimiento,
                texto,
                List.of("Nivel de satisfaccion respaldado por " + positivas + " calificaciones de 4 y 5 estrellas."),
                negativas > 0
                        ? List.of("Revisar los " + negativas + " comentarios con menor puntaje para ajustar logistica y horarios.")
                        : List.of("Mantener la calidad actual y ampliar la recoleccion de comentarios detallados."),
                "FALLBACK_LOCAL"
        );
    }

    private List<String> leerLista(JsonNode arr) {
        if (arr == null || !arr.isArray()) return List.of();
        List<String> out = new ArrayList<>();
        arr.forEach(n -> { if (!n.asText().isBlank()) out.add(n.asText()); });
        return out;
    }
}

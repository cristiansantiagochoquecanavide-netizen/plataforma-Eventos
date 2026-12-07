package com.plataformaeventos.inscripciones.servicio;

import com.plataformaeventos.asistencias.modelo.Asistencia;
import com.plataformaeventos.asistencias.repositorio.AsistenciaRepository;
import com.plataformaeventos.eventos.modelo.EstadoEvento;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.inscripciones.dto.DisponibilidadEventoRespuesta;
import com.plataformaeventos.inscripciones.dto.InscripcionRespuesta;
import com.plataformaeventos.inscripciones.dto.HistorialParticipacionRespuesta;
import com.plataformaeventos.inscripciones.dto.ParticipanteInscritoRespuesta;
import com.plataformaeventos.inscripciones.modelo.EstadoInscripcion;
import com.plataformaeventos.inscripciones.modelo.Inscripcion;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.notificaciones.servicio.NotificacionEventoService;
import com.plataformaeventos.eventos.modelo.TipoEntrada;
import com.plataformaeventos.eventos.repositorio.TipoEntradaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Locale;
import java.util.UUID;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final NotificacionEventoService notificaciones;
    private final TipoEntradaRepository tipoEntradaRepository;
    private final com.plataformaeventos.cupones.servicio.CuponDescuentoService cuponService;
    private final com.plataformaeventos.listaespera.servicio.ListaEsperaService listaEsperaService;

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            AsistenciaRepository asistenciaRepository
    ) {
        this(inscripcionRepository, eventoRepository, usuarioRepository, asistenciaRepository, null, null, null, null);
    }

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            AsistenciaRepository asistenciaRepository,
            NotificacionEventoService notificaciones
    ) {
        this(inscripcionRepository, eventoRepository, usuarioRepository, asistenciaRepository, notificaciones, null, null, null);
    }

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            AsistenciaRepository asistenciaRepository,
            NotificacionEventoService notificaciones,
            TipoEntradaRepository tipoEntradaRepository
    ) {
        this(inscripcionRepository, eventoRepository, usuarioRepository, asistenciaRepository, notificaciones, tipoEntradaRepository, null, null);
    }

    @Autowired
    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            AsistenciaRepository asistenciaRepository,
            NotificacionEventoService notificaciones,
            TipoEntradaRepository tipoEntradaRepository,
            com.plataformaeventos.cupones.servicio.CuponDescuentoService cuponService,
            com.plataformaeventos.listaespera.servicio.ListaEsperaService listaEsperaService
    ) {
        this.inscripcionRepository = inscripcionRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.notificaciones = notificaciones;
        this.tipoEntradaRepository = tipoEntradaRepository;
        this.cuponService = cuponService;
        this.listaEsperaService = listaEsperaService;
    }

    @Transactional
    public InscripcionRespuesta inscribir(Long idEvento, String correoUsuario) {
        return inscribir(idEvento, correoUsuario, null, null);
    }

    @Transactional
    public InscripcionRespuesta inscribir(Long idEvento, String correoUsuario, Organizacion organizacion) {
        return inscribir(idEvento, correoUsuario, null, organizacion);
    }

    @Transactional
    @com.plataformaeventos.audit.servicio.OperacionAuditable(modulo = "INSCRIPCIONES", entidad = "INSCRIPCION", accion = "CREAR")
    public InscripcionRespuesta inscribir(Long idEvento, String correoUsuario, Long idTipoEntrada, Organizacion organizacion) {
        return inscribir(idEvento, correoUsuario, idTipoEntrada, null, organizacion);
    }

    @Transactional
    @com.plataformaeventos.audit.servicio.OperacionAuditable(modulo = "INSCRIPCIONES", entidad = "INSCRIPCION", accion = "CREAR")
    public InscripcionRespuesta inscribir(Long idEvento, String correoUsuario, Long idTipoEntrada, String codigoCupon, Organizacion organizacion) {
        Usuario participante = buscarUsuario(correoUsuario);
        Evento evento = (organizacion == null ? eventoRepository.findById(idEvento) : inscripcionRepository.bloquearEvento(idEvento, organizacion.getId()))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con identificador " + idEvento));
        if (organizacion != null && (evento.getOrganizacion() == null || !organizacion.getId().equals(evento.getOrganizacion().getId()))) throw new ExcepcionNoEncontrado("Evento no encontrado con identificador " + idEvento);

        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new IllegalStateException("Solo es posible inscribirse a eventos en estado PUBLICADO");
        }

        if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(OffsetDateTime.now())) {
            throw new IllegalStateException("No es posible inscribirse a un evento que ya ha finalizado");
        }

        TipoEntrada tipoEntrada = null;
        if (idTipoEntrada != null && tipoEntradaRepository != null) {
            tipoEntrada = tipoEntradaRepository.findByIdAndEventoId(idTipoEntrada, idEvento)
                    .orElseThrow(() -> new ExcepcionNoEncontrado("Tipo de entrada no encontrado para este evento"));
            if (!Boolean.TRUE.equals(tipoEntrada.getActivo())) {
                throw new IllegalStateException("La categoria de entrada seleccionada no se encuentra activa");
            }
            long vendidasTipo = inscripcionRepository.countByTipoEntradaIdAndEstado(tipoEntrada.getId(), EstadoInscripcion.CONFIRMADA);
            if (tipoEntrada.getCupoMaximo() != null && vendidasTipo >= tipoEntrada.getCupoMaximo()) {
                throw new IllegalStateException("Las entradas de categoría " + tipoEntrada.getNombre() + " se encuentran agotadas");
            }
        } else if (tipoEntradaRepository != null) {
            List<TipoEntrada> tipos = tipoEntradaRepository.findByEventoIdAndActivoTrueOrderByPrecioAsc(idEvento);
            if (!tipos.isEmpty()) {
                for (TipoEntrada candidato : tipos) {
                    long vendidasTipo = inscripcionRepository.countByTipoEntradaIdAndEstado(candidato.getId(), EstadoInscripcion.CONFIRMADA);
                    if (candidato.getCupoMaximo() == null || vendidasTipo < candidato.getCupoMaximo()) {
                        tipoEntrada = candidato;
                        break;
                    }
                }
                if (tipoEntrada == null) {
                    throw new IllegalStateException("Todas las categorías de entrada para este evento se encuentran agotadas");
                }
            }
        }

        var inscripcionExistente = organizacion == null ? inscripcionRepository.findByEventoIdAndParticipanteId(idEvento, participante.getId()) : inscripcionRepository.findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, participante.getId(), organizacion.getId());
        if (inscripcionExistente.isPresent()) {
            Inscripcion existente = inscripcionExistente.get();
            if (existente.estaConfirmada()) {
                throw new IllegalStateException("Ya cuentas con una inscripción confirmada para este evento");
            }
            validarCuposDisponibles(evento, organizacion);
            String nuevoCodigo = generarCodigoQr(idEvento, participante.getId());
            existente.reactivar(nuevoCodigo);
            if (tipoEntrada != null) existente.setTipoEntrada(tipoEntrada);
            aplicarCuponSiCorresponde(existente, codigoCupon, idEvento, organizacion);
            if (organizacion != null) existente.asignarOrganizacion(organizacion);
            Inscripcion guardada = inscripcionRepository.save(existente);
            if (notificaciones != null && organizacion != null) notificaciones.programarConfirmacion(guardada, organizacion);
            return InscripcionRespuesta.desdeEntidad(guardada);
        }

        validarCuposDisponibles(evento, organizacion);
        String codigoQr = generarCodigoQr(idEvento, participante.getId());
        Inscripcion nuevaInscripcion = new Inscripcion(evento, participante, codigoQr);
        if (tipoEntrada != null) nuevaInscripcion.setTipoEntrada(tipoEntrada);
        aplicarCuponSiCorresponde(nuevaInscripcion, codigoCupon, idEvento, organizacion);
        if (organizacion != null) nuevaInscripcion.asignarOrganizacion(organizacion);
        Inscripcion guardada = inscripcionRepository.save(nuevaInscripcion);
        if (notificaciones != null && organizacion != null) notificaciones.programarConfirmacion(guardada, organizacion);
        return InscripcionRespuesta.desdeEntidad(guardada);
    }

    private void aplicarCuponSiCorresponde(Inscripcion inscripcion, String codigoCupon, Long idEvento, Organizacion organizacion) {
        if (codigoCupon == null || codigoCupon.isBlank() || cuponService == null || organizacion == null) return;
        var cupon = cuponService.validarYConsumir(codigoCupon, idEvento, organizacion);
        var descuento = cupon.calcularDescuento(inscripcion.getMontoPagado());
        inscripcion.aplicarCupon(cupon, descuento);
    }

    @Transactional(readOnly = true)
    public List<InscripcionRespuesta> listarMisInscripciones(String correoUsuario) {
        return listarMisInscripciones(correoUsuario, null);
    }
    @Transactional(readOnly = true)
    public List<InscripcionRespuesta> listarMisInscripciones(String correoUsuario, Organizacion organizacion) {
        Usuario participante = buscarUsuario(correoUsuario);
        return (organizacion == null ? inscripcionRepository.findByParticipanteIdConEvento(participante.getId()) : inscripcionRepository.findByParticipanteIdAndOrganizacionIdConEvento(participante.getId(), organizacion.getId()))
                .stream()
                .map(InscripcionRespuesta::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistorialParticipacionRespuesta> listarMiHistorial(String correoUsuario, Organizacion organizacion) {
        Usuario participante = buscarUsuario(correoUsuario);
        List<Inscripcion> inscripciones = organizacion == null
                ? inscripcionRepository.findByParticipanteIdConEvento(participante.getId())
                : inscripcionRepository.findByParticipanteIdAndOrganizacionIdConEvento(participante.getId(), organizacion.getId());

        if (inscripciones.isEmpty()) return List.of();

        Map<Long, Asistencia> asistencias = asistenciaRepository.findByInscripcionIdIn(
                        inscripciones.stream().map(Inscripcion::getId).toList())
                .stream()
                .collect(Collectors.toMap(a -> a.getInscripcion().getId(), Function.identity()));

        return inscripciones.stream()
                .map(inscripcion -> HistorialParticipacionRespuesta.desde(inscripcion, asistencias.get(inscripcion.getId())))
                .toList();
    }

    @Transactional
    public InscripcionRespuesta cancelarInscripcion(Long idInscripcion, String correoUsuario) {
        return cancelarInscripcion(idInscripcion, correoUsuario, null);
    }

    @Transactional
    @com.plataformaeventos.audit.servicio.OperacionAuditable(modulo = "INSCRIPCIONES", entidad = "INSCRIPCION", accion = "CANCELAR")
    public InscripcionRespuesta cancelarInscripcion(Long idInscripcion, String correoUsuario, Organizacion organizacion) {
        Usuario participante = buscarUsuario(correoUsuario);
        Inscripcion inscripcion = (organizacion == null ? inscripcionRepository.findByIdAndParticipanteId(idInscripcion, participante.getId()) : inscripcionRepository.findByIdAndParticipanteIdAndOrganizacionId(idInscripcion, participante.getId(), organizacion.getId()))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Inscripción no encontrada o no pertenece al usuario autenticado"));

        if (!inscripcion.estaConfirmada()) {
            throw new IllegalStateException("La inscripción ya se encuentra cancelada");
        }

        Evento evento = inscripcion.getEvento();
        if (evento.getEstado() == EstadoEvento.FINALIZADO ||
                (evento.getFechaFin() != null && evento.getFechaFin().isBefore(OffsetDateTime.now()))) {
            throw new IllegalStateException("No es posible cancelar la inscripción a un evento que ya ha finalizado");
        }

        inscripcion.cancelar();
        if (notificaciones != null && organizacion != null) notificaciones.cancelarPendientesInscripcion(inscripcion, organizacion);
        Inscripcion guardada = inscripcionRepository.save(inscripcion);
        if (listaEsperaService != null && organizacion != null) {
            listaEsperaService.promoverSiguienteSiHayCupo(evento, organizacion);
        }
        return InscripcionRespuesta.desdeEntidad(guardada);
    }

    @Transactional(readOnly = true)
    public DisponibilidadEventoRespuesta consultarDisponibilidad(Long idEvento, String correoUsuario) {
        return consultarDisponibilidad(idEvento, correoUsuario, null);
    }

    @Transactional(readOnly = true)
    public DisponibilidadEventoRespuesta consultarDisponibilidad(Long idEvento, String correoUsuario, Organizacion organizacion) {
        Evento evento = (organizacion == null ? eventoRepository.findById(idEvento) : eventoRepository.findByIdAndOrganizacionId(idEvento, organizacion.getId()))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con identificador " + idEvento));
        if (organizacion != null && (evento.getOrganizacion() == null || !organizacion.getId().equals(evento.getOrganizacion().getId()))) throw new ExcepcionNoEncontrado("Evento no encontrado con identificador " + idEvento);

        long cuposOcupados = organizacion == null ? inscripcionRepository.countByEventoIdAndEstado(idEvento, EstadoInscripcion.CONFIRMADA) : inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(idEvento, organizacion.getId(), EstadoInscripcion.CONFIRMADA);
        Integer aforo = evento.getAforoMaximo();
        Integer cuposDisponibles = aforo != null ? Math.max(0, aforo - (int) cuposOcupados) : null;
        boolean tieneCupo = aforo == null || cuposDisponibles > 0;

        boolean estaInscrito = false;
        Long idInscripcionActiva = null;

        if (correoUsuario != null && !correoUsuario.isBlank()) {
            var usuarioOpt = usuarioRepository.findByCorreo(correoUsuario.trim().toLowerCase(Locale.ROOT));
            if (usuarioOpt.isPresent()) {
                var insOpt = organizacion == null ? inscripcionRepository.findByEventoIdAndParticipanteId(idEvento, usuarioOpt.get().getId()) : inscripcionRepository.findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, usuarioOpt.get().getId(), organizacion.getId());
                if (insOpt.isPresent() && insOpt.get().estaConfirmada()) {
                    estaInscrito = true;
                    idInscripcionActiva = insOpt.get().getId();
                }
            }
        }

        return new DisponibilidadEventoRespuesta(
                idEvento,
                aforo,
                cuposOcupados,
                cuposDisponibles,
                tieneCupo,
                estaInscrito,
                idInscripcionActiva
        );
    }

    private void validarCuposDisponibles(Evento evento, Organizacion organizacion) {
        if (evento.getAforoMaximo() != null) {
            long cuposOcupados = organizacion == null
                    ? inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CONFIRMADA)
                    : inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(evento.getId(), organizacion.getId(), EstadoInscripcion.CONFIRMADA);
            if (cuposOcupados >= evento.getAforoMaximo()) {
                throw new IllegalStateException("No hay cupos disponibles para este evento. Aforo completo.");
            }
        }
    }

    private Usuario buscarUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Usuario no encontrado con correo " + correo));
    }

    @Transactional(readOnly = true)
    public List<ParticipanteInscritoRespuesta> listarParticipantes(Long idEvento, Organizacion organizacion) {
        List<Inscripcion> inscripciones;
        if (idEvento != null && idEvento > 0) {
            inscripciones = organizacion == null
                    ? inscripcionRepository.findByEventoIdConDetalles(idEvento)
                    : inscripcionRepository.findByEventoIdAndOrganizacionIdConDetalles(idEvento, organizacion.getId());
        } else {
            inscripciones = organizacion == null
                    ? inscripcionRepository.findAllConDetalles()
                    : inscripcionRepository.findByOrganizacionIdConDetalles(organizacion.getId());
        }
        return inscripciones.stream()
                .map(ParticipanteInscritoRespuesta::desdeEntidad)
                .toList();
    }

    private String generarCodigoQr(Long idEvento, Long idParticipante) {
        return "INS-" + idEvento + "-" + idParticipante + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

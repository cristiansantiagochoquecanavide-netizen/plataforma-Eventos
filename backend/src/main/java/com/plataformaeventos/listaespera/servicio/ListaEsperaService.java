package com.plataformaeventos.listaespera.servicio;

import com.plataformaeventos.audit.servicio.OperacionAuditable;
import com.plataformaeventos.eventos.modelo.EstadoEvento;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.modelo.TipoEntrada;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.eventos.repositorio.TipoEntradaRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.inscripciones.modelo.EstadoInscripcion;
import com.plataformaeventos.inscripciones.modelo.Inscripcion;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.listaespera.dto.ListaEsperaDtos.*;
import com.plataformaeventos.listaespera.modelo.ListaEspera;
import com.plataformaeventos.listaespera.modelo.ListaEspera.EstadoListaEspera;
import com.plataformaeventos.listaespera.repositorio.ListaEsperaRepository;
import com.plataformaeventos.notificaciones.servicio.NotificacionEventoService;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ListaEsperaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListaEsperaService.class);

    private final ListaEsperaRepository listaEsperaRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final TipoEntradaRepository tipoEntradaRepository;
    private final NotificacionEventoService notificaciones;

    @Autowired
    public ListaEsperaService(
            ListaEsperaRepository listaEsperaRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            TipoEntradaRepository tipoEntradaRepository,
            NotificacionEventoService notificaciones
    ) {
        this.listaEsperaRepository = listaEsperaRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.tipoEntradaRepository = tipoEntradaRepository;
        this.notificaciones = notificaciones;
    }

    @Transactional
    @OperacionAuditable(modulo = "LISTA_ESPERA", entidad = "LISTA_ESPERA", accion = "UNIRSE")
    public EntradaListaEsperaRespuesta unirse(Long idEvento, Long idTipoEntrada, String correoUsuario, Organizacion org) {
        Usuario participante = buscarUsuario(correoUsuario);
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));

        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new IllegalStateException("Solo puedes unirte a la lista de espera de eventos publicados");
        }
        if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(OffsetDateTime.now())) {
            throw new IllegalStateException("No es posible unirse a la lista de espera de un evento finalizado");
        }

        var insOpt = inscripcionRepository.findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, participante.getId(), org.getId());
        if (insOpt.isPresent() && insOpt.get().estaConfirmada()) {
            throw new IllegalStateException("Ya tienes una inscripcion confirmada en este evento");
        }

        long inscritos = inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(idEvento, org.getId(), EstadoInscripcion.CONFIRMADA);
        if (evento.getAforoMaximo() == null || inscritos < evento.getAforoMaximo()) {
            throw new IllegalStateException("El evento aun tiene cupos disponibles; puedes inscribirte directamente");
        }

        final TipoEntrada tipoEntrada = idTipoEntrada == null ? null : tipoEntradaRepository.findByIdAndEventoId(idTipoEntrada, idEvento)
                .orElseThrow(() -> new ExcepcionNoEncontrado("Tipo de entrada no encontrado para este evento"));

        ListaEspera registro = listaEsperaRepository
                .findByEventoIdAndParticipanteIdAndOrganizacionId(idEvento, participante.getId(), org.getId())
                .map(existente -> {
                    if (existente.getEstado() == EstadoListaEspera.EN_ESPERA) {
                        throw new IllegalStateException("Ya te encuentras en la lista de espera de este evento");
                    }
                    existente.reactivar(tipoEntrada);
                    return existente;
                })
                .orElseGet(() -> new ListaEspera(org, evento, participante, tipoEntrada));

        ListaEspera guardado = listaEsperaRepository.save(registro);
        int posicion = calcularPosicion(idEvento, org.getId(), guardado.getId());
        return EntradaListaEsperaRespuesta.desde(guardado, posicion);
    }

    @Transactional(readOnly = true)
    public List<EntradaListaEsperaRespuesta> listarMisSolicitudes(String correoUsuario, Organizacion org) {
        Usuario participante = buscarUsuario(correoUsuario);
        List<ListaEspera> mias = listaEsperaRepository.findByParticipanteIdAndOrganizacionIdConEvento(participante.getId(), org.getId());
        return mias.stream().map(l -> {
            Integer pos = l.getEstado() == EstadoListaEspera.EN_ESPERA
                    ? calcularPosicion(l.getEvento().getId(), org.getId(), l.getId())
                    : null;
            return EntradaListaEsperaRespuesta.desde(l, pos);
        }).toList();
    }

    @Transactional(readOnly = true)
    public ResumenListaEsperaRespuesta consultarPorEvento(Long idEvento, Organizacion org) {
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));

        long inscritos = inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(idEvento, org.getId(), EstadoInscripcion.CONFIRMADA);
        List<ListaEspera> todos = listaEsperaRepository.findByEventoIdAndOrganizacionIdConDetalles(idEvento, org.getId());

        long enEspera = 0;
        long promovidos = 0;
        long cancelados = 0;
        int pos = 1;
        List<EntradaListaEsperaRespuesta> cola = new ArrayList<>();
        for (ListaEspera l : todos) {
            Integer posicion = null;
            if (l.getEstado() == EstadoListaEspera.EN_ESPERA) {
                enEspera++;
                posicion = pos++;
            } else if (l.getEstado() == EstadoListaEspera.PROMOVIDO) {
                promovidos++;
            } else {
                cancelados++;
            }
            cola.add(EntradaListaEsperaRespuesta.desde(l, posicion));
        }

        return new ResumenListaEsperaRespuesta(
                evento.getId(), evento.getNombre(), evento.getAforoMaximo(),
                inscritos, enEspera, promovidos, cancelados, cola
        );
    }

    @Transactional
    @OperacionAuditable(modulo = "LISTA_ESPERA", entidad = "LISTA_ESPERA", accion = "CANCELAR")
    public EntradaListaEsperaRespuesta cancelar(Long id, String correoActor, boolean esGestor, Organizacion org) {
        ListaEspera entrada = listaEsperaRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Registro de lista de espera no encontrado"));
        if (!esGestor && !entrada.getParticipante().getCorreo().equalsIgnoreCase(correoActor)) {
            throw new IllegalStateException("No puedes cancelar la solicitud de otro participante");
        }
        if (entrada.getEstado() != EstadoListaEspera.EN_ESPERA) {
            throw new IllegalStateException("Solo se pueden cancelar solicitudes en estado EN_ESPERA");
        }
        entrada.cancelar();
        return EntradaListaEsperaRespuesta.desde(listaEsperaRepository.save(entrada), null);
    }

    @Transactional
    @OperacionAuditable(modulo = "LISTA_ESPERA", entidad = "LISTA_ESPERA", accion = "PROMOVER")
    public EntradaListaEsperaRespuesta promoverManualmente(Long id, Organizacion org) {
        ListaEspera entrada = listaEsperaRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Registro de lista de espera no encontrado"));
        if (entrada.getEstado() != EstadoListaEspera.EN_ESPERA) {
            throw new IllegalStateException("Solo se pueden promover solicitudes en estado EN_ESPERA");
        }
        promoverEntrada(entrada, org, true);
        return EntradaListaEsperaRespuesta.desde(listaEsperaRepository.save(entrada), null);
    }

    @Transactional
    public Optional<ListaEspera> promoverSiguienteSiHayCupo(Evento evento, Organizacion org) {
        if (evento == null || org == null || evento.getEstado() != EstadoEvento.PUBLICADO) {
            return Optional.empty();
        }
        if (evento.getAforoMaximo() != null) {
            long ocupados = inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(evento.getId(), org.getId(), EstadoInscripcion.CONFIRMADA);
            if (ocupados >= evento.getAforoMaximo()) {
                return Optional.empty();
            }
        }
        List<ListaEspera> cola = listaEsperaRepository.findColaActiva(evento.getId(), org.getId());
        for (ListaEspera candidato : cola) {
            var existente = inscripcionRepository.findByEventoIdAndParticipanteIdAndOrganizacionId(
                    evento.getId(), candidato.getParticipante().getId(), org.getId());
            if (existente.isPresent() && existente.get().estaConfirmada()) {
                candidato.marcarPromovido();
                listaEsperaRepository.save(candidato);
                continue;
            }
            promoverEntrada(candidato, org, false);
            listaEsperaRepository.save(candidato);
            LOGGER.info("Participante {} promovido automaticamente desde lista de espera al evento {}",
                    candidato.getParticipante().getCorreo(), evento.getId());
            return Optional.of(candidato);
        }
        return Optional.empty();
    }

    private void promoverEntrada(ListaEspera entrada, Organizacion org, boolean forzarSinValidarAforo) {
        Evento evento = entrada.getEvento();
        Usuario participante = entrada.getParticipante();
        if (!forzarSinValidarAforo && evento.getAforoMaximo() != null) {
            long ocupados = inscripcionRepository.countByEventoIdAndOrganizacionIdAndEstado(evento.getId(), org.getId(), EstadoInscripcion.CONFIRMADA);
            if (ocupados >= evento.getAforoMaximo()) {
                throw new IllegalStateException("No hay cupos disponibles para promover en este momento");
            }
        }
        String qr = "INS-" + evento.getId() + "-" + participante.getId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Inscripcion inscripcion = inscripcionRepository
                .findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), participante.getId(), org.getId())
                .map(ex -> {
                    ex.reactivar(qr);
                    return ex;
                })
                .orElseGet(() -> new Inscripcion(evento, participante, qr));

        inscripcion.asignarOrganizacion(org);
        if (entrada.getTipoEntrada() != null) {
            inscripcion.setTipoEntrada(entrada.getTipoEntrada());
        } else {
            List<TipoEntrada> tipos = tipoEntradaRepository.findByEventoIdAndActivoTrueOrderByPrecioAsc(evento.getId());
            if (!tipos.isEmpty()) inscripcion.setTipoEntrada(tipos.get(0));
        }

        Inscripcion guardada = inscripcionRepository.save(inscripcion);
        entrada.marcarPromovido();
        if (notificaciones != null) {
            try {
                notificaciones.programarConfirmacion(guardada, org);
            } catch (Exception ex) {
                LOGGER.warn("No se pudo programar notificacion de promocion waitlist: {}", ex.getMessage());
            }
        }
    }

    private int calcularPosicion(Long idEvento, Long idOrg, Long idListaEspera) {
        List<ListaEspera> cola = listaEsperaRepository.findColaActiva(idEvento, idOrg);
        for (int i = 0; i < cola.size(); i++) {
            if (cola.get(i).getId().equals(idListaEspera)) return i + 1;
        }
        return cola.size();
    }

    private Usuario buscarUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Usuario no encontrado con correo " + correo));
    }
}

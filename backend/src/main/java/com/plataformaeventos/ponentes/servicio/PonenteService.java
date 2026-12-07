package com.plataformaeventos.ponentes.servicio;

import com.plataformaeventos.audit.servicio.OperacionAuditable;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.ponentes.dto.PonenteDtos.*;
import com.plataformaeventos.ponentes.modelo.EventoPonente;
import com.plataformaeventos.ponentes.modelo.Ponente;
import com.plataformaeventos.ponentes.repositorio.EventoPonenteRepository;
import com.plataformaeventos.ponentes.repositorio.PonenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PonenteService {

    private final PonenteRepository ponenteRepository;
    private final EventoPonenteRepository eventoPonenteRepository;
    private final EventoRepository eventoRepository;

    public PonenteService(PonenteRepository ponenteRepository,
                          EventoPonenteRepository eventoPonenteRepository,
                          EventoRepository eventoRepository) {
        this.ponenteRepository = ponenteRepository;
        this.eventoPonenteRepository = eventoPonenteRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<PonenteRespuesta> listar(Organizacion org, boolean soloActivos) {
        List<Ponente> lista = soloActivos
                ? ponenteRepository.findByOrganizacionIdAndActivoTrueOrderByNombreCompletoAsc(org.getId())
                : ponenteRepository.findByOrganizacionIdOrderByNombreCompletoAsc(org.getId());
        return lista.stream().map(PonenteRespuesta::desde).toList();
    }

    @Transactional
    @OperacionAuditable(modulo = "PONENTES", entidad = "PONENTE", accion = "CREAR")
    public PonenteRespuesta crear(GuardarPonenteSolicitud req, Organizacion org) {
        Ponente ponente = new Ponente(org, req.nombreCompleto(), req.especialidad(),
                req.empresa(), req.biografia(), req.fotoUrl(), req.redSocial());
        return PonenteRespuesta.desde(ponenteRepository.save(ponente));
    }

    @Transactional
    @OperacionAuditable(modulo = "PONENTES", entidad = "PONENTE", accion = "ACTUALIZAR")
    public PonenteRespuesta actualizar(Long id, GuardarPonenteSolicitud req, Organizacion org) {
        Ponente ponente = ponenteRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Ponente no encontrado con id " + id));
        ponente.actualizar(req.nombreCompleto(), req.especialidad(), req.empresa(),
                req.biografia(), req.fotoUrl(), req.redSocial(), req.activo());
        return PonenteRespuesta.desde(ponenteRepository.save(ponente));
    }

    @Transactional
    @OperacionAuditable(modulo = "PONENTES", entidad = "PONENTE", accion = "ELIMINAR")
    public void eliminar(Long id, Organizacion org) {
        Ponente ponente = ponenteRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Ponente no encontrado con id " + id));
        ponenteRepository.delete(ponente);
    }

    @Transactional(readOnly = true)
    public List<PonenteEventoRespuesta> listarPorEvento(Long idEvento, Organizacion org) {
        eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));
        return eventoPonenteRepository.findByEventoIdAndOrganizacionIdConPonente(idEvento, org.getId())
                .stream().map(PonenteEventoRespuesta::desde).toList();
    }

    @Transactional
    @OperacionAuditable(modulo = "PONENTES", entidad = "EVENTO_PONENTE", accion = "ASIGNAR")
    public PonenteEventoRespuesta asignarAEvento(Long idEvento, AsignarPonenteEventoSolicitud req, Organizacion org) {
        Evento evento = eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));
        Ponente ponente = ponenteRepository.findByIdAndOrganizacionId(req.idPonente(), org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Ponente no encontrado con id " + req.idPonente()));

        int orden = req.ordenAparicion() != null ? req.ordenAparicion() : 1;
        EventoPonente asignacion = eventoPonenteRepository
                .findByEventoIdAndPonenteIdAndOrganizacionId(idEvento, ponente.getId(), org.getId())
                .map(existente -> {
                    existente.actualizarAsignacion(req.temaCharla(), orden);
                    return existente;
                })
                .orElseGet(() -> new EventoPonente(org, evento, ponente, req.temaCharla(), orden));

        return PonenteEventoRespuesta.desde(eventoPonenteRepository.save(asignacion));
    }

    @Transactional
    @OperacionAuditable(modulo = "PONENTES", entidad = "EVENTO_PONENTE", accion = "DESASIGNAR")
    public void desasignarDeEvento(Long idEvento, Long idPonente, Organizacion org) {
        EventoPonente asignacion = eventoPonenteRepository
                .findByEventoIdAndPonenteIdAndOrganizacionId(idEvento, idPonente, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("El ponente no esta asignado a este evento"));
        eventoPonenteRepository.delete(asignacion);
    }
}

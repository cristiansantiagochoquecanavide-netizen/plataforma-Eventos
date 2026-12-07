package com.plataformaeventos.cupones.servicio;

import com.plataformaeventos.audit.servicio.OperacionAuditable;
import com.plataformaeventos.cupones.dto.CuponDtos.*;
import com.plataformaeventos.cupones.modelo.CuponDescuento;
import com.plataformaeventos.cupones.repositorio.CuponDescuentoRepository;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.modelo.TipoEntrada;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.eventos.repositorio.TipoEntradaRepository;
import com.plataformaeventos.excepciones.ExcepcionNoEncontrado;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class CuponDescuentoService {

    private final CuponDescuentoRepository cuponRepository;
    private final EventoRepository eventoRepository;
    private final TipoEntradaRepository tipoEntradaRepository;

    public CuponDescuentoService(CuponDescuentoRepository cuponRepository,
                                 EventoRepository eventoRepository,
                                 TipoEntradaRepository tipoEntradaRepository) {
        this.cuponRepository = cuponRepository;
        this.eventoRepository = eventoRepository;
        this.tipoEntradaRepository = tipoEntradaRepository;
    }

    @Transactional(readOnly = true)
    public List<CuponRespuesta> listar(Organizacion org, Long eventoId) {
        List<CuponDescuento> lista = eventoId != null
                ? cuponRepository.findByOrganizacionIdYEvento(org.getId(), eventoId)
                : cuponRepository.findByOrganizacionIdConEvento(org.getId());
        return lista.stream().map(CuponRespuesta::desde).toList();
    }

    @Transactional
    @OperacionAuditable(modulo = "CUPONES", entidad = "CUPON_DESCUENTO", accion = "CREAR")
    public CuponRespuesta crear(GuardarCuponSolicitud req, Organizacion org) {
        String codigo = CuponDescuento.normalizarCodigo(req.codigo());
        if (cuponRepository.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigo).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cupon con el codigo " + codigo);
        }
        Evento evento = resolverEvento(req.idEvento(), org);
        CuponDescuento cupon = new CuponDescuento(org, evento, codigo, req.descripcion(),
                req.tipoDescuento(), req.valor(), req.cupoMaximo(), req.fechaExpiracion());
        if (req.activo() != null) cupon.cambiarEstado(req.activo());
        return CuponRespuesta.desde(cuponRepository.save(cupon));
    }

    @Transactional
    @OperacionAuditable(modulo = "CUPONES", entidad = "CUPON_DESCUENTO", accion = "ACTUALIZAR")
    public CuponRespuesta actualizar(Long id, GuardarCuponSolicitud req, Organizacion org) {
        CuponDescuento cupon = cuponRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Cupon no encontrado con id " + id));
        String codigo = CuponDescuento.normalizarCodigo(req.codigo());
        cuponRepository.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException("Ya existe otro cupon con el codigo " + codigo);
                });
        Evento evento = resolverEvento(req.idEvento(), org);
        cupon.actualizar(evento, codigo, req.descripcion(), req.tipoDescuento(),
                req.valor(), req.cupoMaximo(), req.fechaExpiracion(), req.activo());
        return CuponRespuesta.desde(cuponRepository.save(cupon));
    }

    @Transactional
    @OperacionAuditable(modulo = "CUPONES", entidad = "CUPON_DESCUENTO", accion = "CAMBIAR_ESTADO")
    public CuponRespuesta cambiarEstado(Long id, boolean activo, Organizacion org) {
        CuponDescuento cupon = cuponRepository.findByIdAndOrganizacionId(id, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Cupon no encontrado con id " + id));
        cupon.cambiarEstado(activo);
        return CuponRespuesta.desde(cuponRepository.save(cupon));
    }

    @Transactional(readOnly = true)
    public ValidacionCuponRespuesta validar(ValidarCuponSolicitud req, Organizacion org) {
        BigDecimal precioOriginal = resolverPrecioBase(req.idEvento(), req.idTipoEntrada());
        String codigoNorm;
        try {
            codigoNorm = CuponDescuento.normalizarCodigo(req.codigo());
        } catch (IllegalArgumentException e) {
            return invalido(req.codigo(), e.getMessage(), precioOriginal);
        }

        var opt = cuponRepository.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigoNorm);
        if (opt.isEmpty()) {
            return invalido(codigoNorm, "El codigo de cupon no existe", precioOriginal);
        }
        CuponDescuento cupon = opt.get();
        String error = verificarElegibilidad(cupon, req.idEvento());
        if (error != null) {
            return invalido(codigoNorm, error, precioOriginal);
        }

        BigDecimal descuento = cupon.calcularDescuento(precioOriginal);
        BigDecimal precioFinal = precioOriginal.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new ValidacionCuponRespuesta(
                true,
                "Cupon aplicado correctamente",
                cupon.getCodigo(),
                cupon.getTipoDescuento().name(),
                cupon.getValor(),
                precioOriginal,
                descuento,
                precioFinal
        );
    }

    @Transactional
    public CuponDescuento validarYConsumir(String codigo, Long idEvento, Organizacion org) {
        String codigoNorm = CuponDescuento.normalizarCodigo(codigo);
        CuponDescuento cupon = cuponRepository.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigoNorm)
                .orElseThrow(() -> new IllegalArgumentException("El cupon " + codigoNorm + " no existe"));
        String error = verificarElegibilidad(cupon, idEvento);
        if (error != null) {
            throw new IllegalStateException(error);
        }
        cupon.registrarUso();
        return cuponRepository.save(cupon);
    }

    private String verificarElegibilidad(CuponDescuento cupon, Long idEvento) {
        if (!cupon.isActivo()) return "Este cupon se encuentra inactivo";
        if (cupon.getFechaExpiracion() != null && cupon.getFechaExpiracion().isBefore(OffsetDateTime.now())) {
            return "Este cupon ha expirado";
        }
        if (cupon.getCupoMaximo() != null && cupon.getUsosActuales() >= cupon.getCupoMaximo()) {
            return "Este cupon ya alcanzo su limite de usos";
        }
        if (cupon.getEvento() != null && !cupon.getEvento().getId().equals(idEvento)) {
            return "Este cupon no es valido para este evento";
        }
        return null;
    }

    private BigDecimal resolverPrecioBase(Long idEvento, Long idTipoEntrada) {
        if (idTipoEntrada != null) {
            return tipoEntradaRepository.findByIdAndEventoId(idTipoEntrada, idEvento)
                    .map(TipoEntrada::getPrecio)
                    .orElse(BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
        }
        List<TipoEntrada> tipos = tipoEntradaRepository.findByEventoIdAndActivoTrueOrderByPrecioAsc(idEvento);
        if (!tipos.isEmpty() && tipos.get(0).getPrecio() != null) {
            return tipos.get(0).getPrecio().setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private ValidacionCuponRespuesta invalido(String codigo, String mensaje, BigDecimal precioOriginal) {
        return new ValidacionCuponRespuesta(false, mensaje, codigo, null, null, precioOriginal, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), precioOriginal);
    }

    private Evento resolverEvento(Long idEvento, Organizacion org) {
        if (idEvento == null) return null;
        return eventoRepository.findByIdAndOrganizacionId(idEvento, org.getId())
                .orElseThrow(() -> new ExcepcionNoEncontrado("Evento no encontrado con id " + idEvento));
    }
}

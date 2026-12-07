package com.plataformaeventos.cupones.modelo;

import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Locale;

@Entity
@Table(name = "cupon_descuento")
public class CuponDescuento {

    public enum TipoDescuento { PORCENTAJE, MONTO_FIJO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cupon")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento")
    private Evento evento;

    @Column(nullable = false, length = 40)
    private String codigo;

    @Column(length = 255)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_descuento", nullable = false, length = 20)
    private TipoDescuento tipoDescuento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "cupo_maximo")
    private Integer cupoMaximo;

    @Column(name = "usos_actuales", nullable = false)
    private int usosActuales = 0;

    @Column(name = "fecha_expiracion")
    private OffsetDateTime fechaExpiracion;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    protected CuponDescuento() {}

    public CuponDescuento(Organizacion organizacion, Evento evento, String codigo, String descripcion,
                          TipoDescuento tipoDescuento, BigDecimal valor, Integer cupoMaximo,
                          OffsetDateTime fechaExpiracion) {
        this.organizacion = organizacion;
        this.evento = evento;
        this.codigo = normalizarCodigo(codigo);
        this.descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
        this.tipoDescuento = tipoDescuento;
        validarValor(tipoDescuento, valor);
        this.valor = valor;
        this.cupoMaximo = cupoMaximo;
        this.fechaExpiracion = fechaExpiracion;
        this.activo = true;
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }

    public void actualizar(Evento evento, String codigo, String descripcion, TipoDescuento tipoDescuento,
                           BigDecimal valor, Integer cupoMaximo, OffsetDateTime fechaExpiracion, Boolean activo) {
        this.evento = evento;
        this.codigo = normalizarCodigo(codigo);
        this.descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
        this.tipoDescuento = tipoDescuento;
        validarValor(tipoDescuento, valor);
        this.valor = valor;
        this.cupoMaximo = cupoMaximo;
        this.fechaExpiracion = fechaExpiracion;
        if (activo != null) this.activo = activo;
    }

    public void cambiarEstado(boolean activo) { this.activo = activo; }

    public void registrarUso() {
        if (cupoMaximo != null && usosActuales >= cupoMaximo) {
            throw new IllegalStateException("El cupon ha alcanzado su limite maximo de usos");
        }
        this.usosActuales++;
    }

    public BigDecimal calcularDescuento(BigDecimal precioBase) {
        if (precioBase == null || precioBase.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal descuento;
        if (tipoDescuento == TipoDescuento.PORCENTAJE) {
            descuento = precioBase.multiply(valor).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            descuento = valor.setScale(2, RoundingMode.HALF_UP);
        }
        return descuento.min(precioBase).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public static String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo del cupon es obligatorio");
        }
        return codigo.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    private void validarValor(TipoDescuento tipo, BigDecimal v) {
        if (v == null || v.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor del descuento debe ser mayor a 0");
        }
        if (tipo == TipoDescuento.PORCENTAJE && v.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("El porcentaje de descuento no puede superar 100%");
        }
    }

    public Long getId() { return id; }
    public Organizacion getOrganizacion() { return organizacion; }
    public Evento getEvento() { return evento; }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public TipoDescuento getTipoDescuento() { return tipoDescuento; }
    public BigDecimal getValor() { return valor; }
    public Integer getCupoMaximo() { return cupoMaximo; }
    public int getUsosActuales() { return usosActuales; }
    public OffsetDateTime getFechaExpiracion() { return fechaExpiracion; }
    public boolean isActivo() { return activo; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
}

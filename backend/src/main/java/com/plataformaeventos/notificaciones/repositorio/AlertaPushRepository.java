package com.plataformaeventos.notificaciones.repositorio;

import com.plataformaeventos.notificaciones.modelo.AlertaPush;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AlertaPushRepository extends JpaRepository<AlertaPush, Long> {
    @Query("SELECT a FROM AlertaPush a JOIN FETCH a.evento WHERE a.usuario.id = :idUsuario AND a.organizacion.id = :idOrg ORDER BY a.fechaCreacion DESC")
    List<AlertaPush> findByUsuarioYOrganizacion(@Param("idUsuario") Long idUsuario, @Param("idOrg") Long idOrg);

    @Query("SELECT a FROM AlertaPush a JOIN FETCH a.evento WHERE a.usuario.id = :idUsuario AND a.organizacion.id = :idOrg AND a.leida = false ORDER BY a.fechaCreacion DESC")
    List<AlertaPush> findNoLeidasByUsuarioYOrganizacion(@Param("idUsuario") Long idUsuario, @Param("idOrg") Long idOrg);

    Optional<AlertaPush> findByIdAndUsuarioIdAndOrganizacionId(Long id, Long idUsuario, Long idOrganizacion);

    boolean existsByUsuarioIdAndEventoIdAndTipoAndOrganizacionId(Long idUsuario, Long idEvento, AlertaPush.TipoAlertaPush tipo, Long idOrganizacion);

    @Modifying
    @Query("UPDATE AlertaPush a SET a.leida = true, a.fechaLectura = :ahora WHERE a.usuario.id = :idUsuario AND a.organizacion.id = :idOrg AND a.leida = false")
    int marcarTodasLeidas(@Param("idUsuario") Long idUsuario, @Param("idOrg") Long idOrg, @Param("ahora") OffsetDateTime ahora);
}

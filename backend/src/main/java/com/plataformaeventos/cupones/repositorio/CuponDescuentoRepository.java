package com.plataformaeventos.cupones.repositorio;

import com.plataformaeventos.cupones.modelo.CuponDescuento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CuponDescuentoRepository extends JpaRepository<CuponDescuento, Long> {
    @Query("SELECT c FROM CuponDescuento c LEFT JOIN FETCH c.evento WHERE c.organizacion.id = :idOrg ORDER BY c.fechaCreacion DESC")
    List<CuponDescuento> findByOrganizacionIdConEvento(@Param("idOrg") Long idOrg);

    @Query("SELECT c FROM CuponDescuento c LEFT JOIN FETCH c.evento WHERE c.organizacion.id = :idOrg AND (c.evento IS NULL OR c.evento.id = :idEvento) ORDER BY c.fechaCreacion DESC")
    List<CuponDescuento> findByOrganizacionIdYEvento(@Param("idOrg") Long idOrg, @Param("idEvento") Long idEvento);

    Optional<CuponDescuento> findByIdAndOrganizacionId(Long id, Long idOrganizacion);
    Optional<CuponDescuento> findByOrganizacionIdAndCodigoIgnoreCase(Long idOrganizacion, String codigo);
}

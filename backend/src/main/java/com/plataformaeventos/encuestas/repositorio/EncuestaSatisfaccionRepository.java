package com.plataformaeventos.encuestas.repositorio;

import com.plataformaeventos.encuestas.modelo.EncuestaSatisfaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EncuestaSatisfaccionRepository extends JpaRepository<EncuestaSatisfaccion, Long> {
    @Query("SELECT e FROM EncuestaSatisfaccion e JOIN FETCH e.participante JOIN FETCH e.evento WHERE e.evento.id = :idEvento AND e.organizacion.id = :idOrg ORDER BY e.fechaCreacion DESC")
    List<EncuestaSatisfaccion> findByEventoIdAndOrganizacionIdConDetalles(@Param("idEvento") Long idEvento, @Param("idOrg") Long idOrg);

    @Query("SELECT e FROM EncuestaSatisfaccion e JOIN FETCH e.evento WHERE e.participante.id = :idParticipante AND e.organizacion.id = :idOrg ORDER BY e.fechaCreacion DESC")
    List<EncuestaSatisfaccion> findByParticipanteIdAndOrganizacionIdConEvento(@Param("idParticipante") Long idParticipante, @Param("idOrg") Long idOrg);

    Optional<EncuestaSatisfaccion> findByEventoIdAndParticipanteIdAndOrganizacionId(Long idEvento, Long idParticipante, Long idOrganizacion);
}

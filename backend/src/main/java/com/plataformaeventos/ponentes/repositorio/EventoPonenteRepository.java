package com.plataformaeventos.ponentes.repositorio;

import com.plataformaeventos.ponentes.modelo.EventoPonente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EventoPonenteRepository extends JpaRepository<EventoPonente, Long> {
    @Query("SELECT ep FROM EventoPonente ep JOIN FETCH ep.ponente WHERE ep.evento.id = :idEvento AND ep.organizacion.id = :idOrg ORDER BY ep.ordenAparicion ASC, ep.id ASC")
    List<EventoPonente> findByEventoIdAndOrganizacionIdConPonente(@Param("idEvento") Long idEvento, @Param("idOrg") Long idOrg);

    Optional<EventoPonente> findByEventoIdAndPonenteIdAndOrganizacionId(Long idEvento, Long idPonente, Long idOrganizacion);
}

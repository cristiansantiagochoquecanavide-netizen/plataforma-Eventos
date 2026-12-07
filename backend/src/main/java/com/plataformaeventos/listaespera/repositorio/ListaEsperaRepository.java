package com.plataformaeventos.listaespera.repositorio;

import com.plataformaeventos.listaespera.modelo.ListaEspera;
import com.plataformaeventos.listaespera.modelo.ListaEspera.EstadoListaEspera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ListaEsperaRepository extends JpaRepository<ListaEspera, Long> {
    @Query("SELECT l FROM ListaEspera l JOIN FETCH l.participante JOIN FETCH l.evento LEFT JOIN FETCH l.tipoEntrada WHERE l.evento.id = :idEvento AND l.organizacion.id = :idOrg ORDER BY CASE WHEN l.estado = 'EN_ESPERA' THEN 0 WHEN l.estado = 'PROMOVIDO' THEN 1 ELSE 2 END, l.fechaRegistro ASC, l.id ASC")
    List<ListaEspera> findByEventoIdAndOrganizacionIdConDetalles(@Param("idEvento") Long idEvento, @Param("idOrg") Long idOrg);

    @Query("SELECT l FROM ListaEspera l JOIN FETCH l.participante JOIN FETCH l.evento LEFT JOIN FETCH l.tipoEntrada WHERE l.evento.id = :idEvento AND l.organizacion.id = :idOrg AND l.estado = 'EN_ESPERA' ORDER BY l.fechaRegistro ASC, l.id ASC")
    List<ListaEspera> findColaActiva(@Param("idEvento") Long idEvento, @Param("idOrg") Long idOrg);

    @Query("SELECT l FROM ListaEspera l JOIN FETCH l.evento LEFT JOIN FETCH l.tipoEntrada WHERE l.participante.id = :idParticipante AND l.organizacion.id = :idOrg ORDER BY l.fechaRegistro DESC")
    List<ListaEspera> findByParticipanteIdAndOrganizacionIdConEvento(@Param("idParticipante") Long idParticipante, @Param("idOrg") Long idOrg);

    Optional<ListaEspera> findByEventoIdAndParticipanteIdAndOrganizacionId(Long idEvento, Long idParticipante, Long idOrganizacion);
    Optional<ListaEspera> findByIdAndOrganizacionId(Long id, Long idOrganizacion);
    long countByEventoIdAndOrganizacionIdAndEstado(Long idEvento, Long idOrganizacion, EstadoListaEspera estado);
}

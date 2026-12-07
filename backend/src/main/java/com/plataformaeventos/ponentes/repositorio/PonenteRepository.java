package com.plataformaeventos.ponentes.repositorio;

import com.plataformaeventos.ponentes.modelo.Ponente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PonenteRepository extends JpaRepository<Ponente, Long> {
    List<Ponente> findByOrganizacionIdOrderByNombreCompletoAsc(Long idOrganizacion);
    List<Ponente> findByOrganizacionIdAndActivoTrueOrderByNombreCompletoAsc(Long idOrganizacion);
    Optional<Ponente> findByIdAndOrganizacionId(Long id, Long idOrganizacion);
    Optional<Ponente> findByOrganizacionIdAndNombreCompletoIgnoreCase(Long idOrganizacion, String nombreCompleto);
}

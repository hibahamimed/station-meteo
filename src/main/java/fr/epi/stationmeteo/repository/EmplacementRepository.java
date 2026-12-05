package fr.epi.stationmeteo.repository;

import fr.epi.stationmeteo.domain.Emplacement;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmplacementRepository extends JpaRepository<Emplacement, Long> {

    Optional<Emplacement> findByNomIgnoreCase(String nom);
}
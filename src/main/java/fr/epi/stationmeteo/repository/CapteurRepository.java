package fr.epi.stationmeteo.repository;

import fr.epi.stationmeteo.domain.Capteur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CapteurRepository extends JpaRepository<Capteur, String> {

    long countByActifTrue();
}

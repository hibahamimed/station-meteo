package fr.epi.stationmeteo.repository;

import fr.epi.stationmeteo.domain.Mesure;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MesureRepository extends JpaRepository<Mesure, Long> {

    /** Requete personnalisee : toutes les mesures d'une periode (les plus recentes d'abord). */
    Page<Mesure> findByHorodatageBetweenOrderByHorodatageDesc(
            LocalDateTime debut, LocalDateTime fin, Pageable pageable);

    /** Requete personnalisee : les mesures d'un capteur sur une periode. */
    Page<Mesure> findByCapteurIdAndHorodatageBetweenOrderByHorodatageDesc(
            String capteurId, LocalDateTime debut, LocalDateTime fin, Pageable pageable);

    /** Supprime l'historique d'un capteur (appele avant la suppression du capteur). */
    void deleteByCapteurId(String capteurId);
}

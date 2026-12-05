package fr.epi.stationmeteo.service;

import fr.epi.stationmeteo.domain.Capteur;
import fr.epi.stationmeteo.domain.Mesure;
import fr.epi.stationmeteo.repository.CapteurRepository;
import fr.epi.stationmeteo.repository.MesureRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MesureService {

    private static final Logger log = LoggerFactory.getLogger(MesureService.class);

    private static final LocalDateTime TRES_TOT = LocalDateTime.of(1970, 1, 1, 0, 0);
    private static final LocalDateTime TRES_TARD = LocalDateTime.of(2999, 12, 31, 23, 59);

    private final MesureRepository mesureRepository;
    private final CapteurRepository capteurRepository;
    private final ApplicationEventPublisher evenements;

    public MesureService(MesureRepository mesureRepository, CapteurRepository capteurRepository,
                         ApplicationEventPublisher evenements) {
        this.mesureRepository = mesureRepository;
        this.capteurRepository = capteurRepository;
        this.evenements = evenements;
    }

    /**
     * Enregistre une mesure recue par MQTT, puis publie un evenement (etape 5 : diffusion WebSocket).
     * Un capteur inconnu est ignore (message journalise).
     */
    public Optional<Mesure> enregistrer(String capteurId, Double temperature, Double humidite) {
        Optional<Capteur> capteur = capteurRepository.findById(capteurId);
        if (capteur.isEmpty()) {
            log.warn("[MQTT] Capteur inconnu « {} » : declarez-le d'abord dans l'ecran Capteurs. Message ignore.",
                    capteurId);
            return Optional.empty();
        }
        Mesure mesure = mesureRepository.save(
                new Mesure(capteur.get(), LocalDateTime.now(), temperature, humidite));
        log.info("[DB] Mesure enregistree : capteur {} -> {} °C, {} %", capteurId, temperature, humidite);
        evenements.publishEvent(new MesureEnregistree(capteurId, temperature, humidite, mesure.getHorodatage()));
        return Optional.of(mesure);
    }

    /** Historique filtrable : par capteur et/ou par periode (dates incluses), pagine. */
    @Transactional(readOnly = true)
    public Page<Mesure> rechercher(String capteurId, LocalDate debut, LocalDate fin, Pageable pageable) {
        LocalDateTime d = debut != null ? debut.atStartOfDay() : TRES_TOT;
        LocalDateTime f = fin != null ? fin.atTime(LocalTime.of(23, 59, 59, 999_000_000)) : TRES_TARD;
        if (capteurId == null || capteurId.isBlank()) {
            return mesureRepository.findByHorodatageBetweenOrderByHorodatageDesc(d, f, pageable);
        }
        return mesureRepository.findByCapteurIdAndHorodatageBetweenOrderByHorodatageDesc(
                capteurId, d, f, pageable);
    }

    @Transactional(readOnly = true)
    public long compter() {
        return mesureRepository.count();
    }
}

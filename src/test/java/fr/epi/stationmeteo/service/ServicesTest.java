package fr.epi.stationmeteo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.epi.stationmeteo.domain.Mesure;
import fr.epi.stationmeteo.repository.CapteurRepository;
import fr.epi.stationmeteo.repository.MesureRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/** Test des services avec une vraie base H2 en memoire (pas besoin de PostgreSQL). */
@DataJpaTest
@Import({CapteurService.class, MesureService.class})
class ServicesTest {

    @Autowired
    private CapteurService capteurService;
    @Autowired
    private MesureService mesureService;
    @Autowired
    private CapteurRepository capteurRepository;
    @Autowired
    private MesureRepository mesureRepository;

    @BeforeEach
    void creerLesCapteurs() {
        capteurService.creer("C01", "Capteur Serre", "Temp/Hum", "Serre A1", true);
        capteurService.creer("C02", "Capteur Ext", "Temp/Hum", "Toit Bâtiment B", true);
    }

    @Test
    void identifiantDejaUtiliseEstRefuse() {
        assertThatThrownBy(() -> capteurService.creer("C01", "Doublon", "Temp/Hum", "Serre A1", true))
                .isInstanceOf(IdentifiantDejaUtiliseException.class);
    }

    @Test
    void unEmplacementExistantEstReutilise() {
        capteurService.creer("C03", "Autre capteur", "Temp/Hum", "serre a1", true); // casse differente

        assertThat(capteurService.obtenir("C03").getEmplacement().getId())
                .isEqualTo(capteurService.obtenir("C01").getEmplacement().getId());
    }

    @Test
    void modifierChangeLeNom() {
        capteurService.modifier("C01", "Nouveau nom", "Temp/Hum", "Serre A1", false);

        assertThat(capteurService.obtenir("C01").getNom()).isEqualTo("Nouveau nom");
        assertThat(capteurService.obtenir("C01").isActif()).isFalse();
    }

    @Test
    void mesureDUnCapteurConnuEstPersistee() {
        assertThat(mesureService.enregistrer("C01", 22.5, 65.0)).isPresent();

        assertThat(mesureRepository.count()).isEqualTo(1);
    }

    @Test
    void mesureDUnCapteurInconnuEstIgnoree() {
        assertThat(mesureService.enregistrer("XXX", 22.5, 65.0)).isEmpty();

        assertThat(mesureRepository.count()).isZero();
    }

    @Test
    void filtrageParCapteurEtParPeriode() {
        mesureService.enregistrer("C01", 22.5, 65.0);
        mesureService.enregistrer("C01", 22.7, 64.0);
        mesureService.enregistrer("C02", 19.8, 70.0);
        PageRequest page = PageRequest.of(0, 10);

        Page<Mesure> toutes = mesureService.rechercher("", null, null, page);
        Page<Mesure> deC01 = mesureService.rechercher("C01", null, null, page);
        Page<Mesure> aujourdhui = mesureService.rechercher("C02", LocalDate.now(), LocalDate.now(), page);
        Page<Mesure> avant = mesureService.rechercher("C01", LocalDate.now().minusDays(2),
                LocalDate.now().minusDays(1), page);

        assertThat(toutes.getTotalElements()).isEqualTo(3);
        assertThat(deC01.getTotalElements()).isEqualTo(2);
        assertThat(aujourdhui.getTotalElements()).isEqualTo(1);
        assertThat(avant.getTotalElements()).isZero();
    }

    @Test
    void supprimerUnCapteurSupprimeSonHistorique() {
        mesureService.enregistrer("C01", 22.5, 65.0);

        capteurService.supprimer("C01");

        assertThat(capteurRepository.existsById("C01")).isFalse();
        assertThat(mesureRepository.count()).isZero();
    }
}

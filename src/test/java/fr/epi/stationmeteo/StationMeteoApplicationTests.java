package fr.epi.stationmeteo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.epi.stationmeteo.config.MessageAccueil;
import fr.epi.stationmeteo.config.StationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Demarre toute l'application avec la base H2 en memoire. Le test pointe vers un broker inexistant
 * et un client-id different : il ne perturbe donc jamais l'application lancee en parallele.
 */
@SpringBootTest(properties = {
        "station.mqtt.broker-url=tcp://localhost:1",
        "station.mqtt.client-id=station-meteo-test"
})
@ActiveProfiles("h2")
class StationMeteoApplicationTests {

    @Autowired
    private MessageAccueil messageAccueil;
    @Autowired
    private StationInfo stationInfo;

    @Test
    void lesDeuxBeansDeLEtape1SontInjectes() {
        assertThat(stationInfo.getNom()).isNotBlank();                    // injection par constructeur
        assertThat(messageAccueil.getStationInfo()).isSameAs(stationInfo); // injection par setter
        assertThat(messageAccueil.getTexte()).isNotBlank();
    }
}

package fr.epi.stationmeteo.mqtt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.epi.stationmeteo.config.MqttConfig;
import fr.epi.stationmeteo.service.MesureService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

/**
 * Recoit chaque message du canal (etape 3), puis le persiste (etape 4).
 * Regle d'or : cette methode ne laisse JAMAIS remonter d'exception, sinon l'adaptateur
 * croit a une erreur grave et perd sa connexion.
 */
@Component
public class MesureMqttListener {

    private static final Logger log = LoggerFactory.getLogger(MesureMqttListener.class);
    private static final Pattern TOPIC_CAPTEUR = Pattern.compile("^meteo/capteur/([^/]+)/data$");

    private final ObjectMapper objectMapper;
    private final MqttConsole console;
    private final MesureService mesureService;

    public MesureMqttListener(ObjectMapper objectMapper, MqttConsole console, MesureService mesureService) {
        this.objectMapper = objectMapper;
        this.console = console;
        this.mesureService = mesureService;
    }

    @ServiceActivator(inputChannel = MqttConfig.CANAL_MESURES)
    public void recevoir(Message<String> message) {
        String payload = message.getPayload();
        String topic = message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC, String.class);

        log.info("[MQTT {}] message recu : {}", topic, payload);   // etape 3 : trace en console
        console.ajouterMessage(topic, payload);                    // ecran « Console MQTT »

        try {
            traiter(topic, payload);                               // etape 4 : persistance
        } catch (RuntimeException e) {
            log.error("[MQTT] Erreur pendant le traitement du message, ignore : {}", e.getMessage(), e);
        }
    }

    void traiter(String topic, String payload) {
        MesureMessage mesure = parser(payload);
        if (mesure == null) {
            return;
        }
        String capteurId = mesure.getSensorId() != null ? mesure.getSensorId() : idDepuisTopic(topic);
        if (capteurId == null || mesure.getTemperature() == null || mesure.getHumidity() == null) {
            log.warn("[MQTT] Message incomplet (sensorId, temperature et humidity requis), ignore : {}", payload);
            return;
        }
        mesureService.enregistrer(capteurId, mesure.getTemperature(), mesure.getHumidity());
    }

    /** Isolee pour etre testable sans Spring ni broker. Retourne null si le JSON est illisible. */
    MesureMessage parser(String payload) {
        try {
            return objectMapper.readValue(payload, MesureMessage.class);
        } catch (JsonProcessingException e) {
            log.warn("[MQTT] Message JSON illisible, ignore : {}", payload);
            return null;
        }
    }

    /** Secours : si le JSON n'a pas de sensorId, on le lit dans le topic meteo/capteur/{id}/data. */
    String idDepuisTopic(String topic) {
        if (topic == null) {
            return null;
        }
        Matcher matcher = TOPIC_CAPTEUR.matcher(topic);
        return matcher.matches() ? matcher.group(1) : null;
    }
}

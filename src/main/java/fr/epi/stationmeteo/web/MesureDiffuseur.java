package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.config.WebSocketConfig;
import fr.epi.stationmeteo.service.MesureEnregistree;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Pousse chaque nouvelle mesure vers tous les navigateurs abonnes a /topic/mesures (STOMP).
 * Ne laisse jamais remonter d'exception : une page fermee ne doit pas annuler l'enregistrement.
 */
@Component
public class MesureDiffuseur {

    private static final Logger log = LoggerFactory.getLogger(MesureDiffuseur.class);

    private final SimpMessagingTemplate messagerie;

    public MesureDiffuseur(SimpMessagingTemplate messagerie) {
        this.messagerie = messagerie;
    }

    @EventListener
    public void surMesure(MesureEnregistree mesure) {
        try {
            Map<String, Object> corps = new LinkedHashMap<>();
            corps.put("capteurId", mesure.capteurId());
            corps.put("temperature", mesure.temperature());
            corps.put("humidite", mesure.humidite());
            corps.put("horodatage", mesure.horodatage().toString());
            messagerie.convertAndSend(WebSocketConfig.SUJET_MESURES, corps);
            log.info("[WS] Mesure poussee vers {} : capteur {}", WebSocketConfig.SUJET_MESURES, mesure.capteurId());
        } catch (Exception e) {
            log.warn("[WS] Diffusion ignoree : {}", e.getMessage());
        }
    }
}

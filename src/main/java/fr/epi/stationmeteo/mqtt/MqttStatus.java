package fr.epi.stationmeteo.mqtt;

import fr.epi.stationmeteo.config.MqttProperties;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.integration.mqtt.event.MqttConnectionFailedEvent;
import org.springframework.integration.mqtt.event.MqttSubscribedEvent;
import org.springframework.stereotype.Component;

/**
 * Suit l'etat de la connexion au broker grace aux evenements publies par l'adaptateur.
 * Si le broker est eteint, l'application demarre quand meme : l'adaptateur reessaie regulierement.
 */
@Component
public class MqttStatus {

    private static final Logger log = LoggerFactory.getLogger(MqttStatus.class);

    private final AtomicBoolean connecte = new AtomicBoolean(false);
    private final MqttProperties mqttProperties;
    private final MqttConsole console;

    public MqttStatus(MqttProperties mqttProperties, MqttConsole console) {
        this.mqttProperties = mqttProperties;
        this.console = console;
    }

    @EventListener
    public void surAbonnement(MqttSubscribedEvent event) {
        connecte.set(true);
        log.info("[MQTT] Connexion au broker reussie ({}), abonne au topic {}",
                mqttProperties.getBrokerUrl(), mqttProperties.getTopic());
        console.ajouterInfo("Abonne au topic : " + mqttProperties.getTopic());
    }

    @EventListener
    public void surPerteDeConnexion(MqttConnectionFailedEvent event) {
        connecte.set(false);
        log.warn("[MQTT] Broker injoignable ou connexion perdue ({}). Nouvelle tentative automatique.",
                mqttProperties.getBrokerUrl());
    }

    public boolean isConnecte() {
        return connecte.get();
    }

    public String getBrokerUrl() {
        return mqttProperties.getBrokerUrl();
    }
}

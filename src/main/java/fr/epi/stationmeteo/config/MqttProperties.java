package fr.epi.stationmeteo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Porte-valeurs : lit les parametres MQTT de application.yml (rien n'est ecrit en dur dans le code). */
@Component
public class MqttProperties {

    private final String brokerUrl;
    private final String clientId;
    private final String topic;
    private final int qos;

    public MqttProperties(
            @Value("${station.mqtt.broker-url}") String brokerUrl,
            @Value("${station.mqtt.client-id}") String clientId,
            @Value("${station.mqtt.topic}") String topic,
            @Value("${station.mqtt.qos}") int qos) {
        this.brokerUrl = brokerUrl;
        this.clientId = clientId;
        this.topic = topic;
        this.qos = qos;
    }

    public String getBrokerUrl() {
        return brokerUrl;
    }

    public String getClientId() {
        return clientId;
    }

    public String getTopic() {
        return topic;
    }

    public int getQos() {
        return qos;
    }
}

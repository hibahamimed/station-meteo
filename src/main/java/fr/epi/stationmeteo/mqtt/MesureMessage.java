package fr.epi.stationmeteo.mqtt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO du message MQTT : ses champs portent EXACTEMENT les cles du JSON publie par les capteurs.
 * Exemple : {"sensorId":"C01","temperature":22.5,"humidity":65}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MesureMessage {

    private String sensorId;
    private Double temperature;
    private Double humidity;

    public MesureMessage() {
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }
}

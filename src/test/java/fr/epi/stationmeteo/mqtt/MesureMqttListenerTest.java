package fr.epi.stationmeteo.mqtt;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Test unitaire : sans Spring, sans broker, sans base de donnees. */
class MesureMqttListenerTest {

    private MesureMqttListener listener;

    @BeforeEach
    void init() {
        listener = new MesureMqttListener(new ObjectMapper(), new MqttConsole());
    }

    @Test
    void parserLitUnJsonValide() {
        MesureMessage m = listener.parser("{\"sensorId\":\"C01\",\"temperature\":22.5,\"humidity\":65}");

        assertThat(m).isNotNull();
        assertThat(m.getSensorId()).isEqualTo("C01");
        assertThat(m.getTemperature()).isEqualTo(22.5);
        assertThat(m.getHumidity()).isEqualTo(65.0);
    }

    @Test
    void parserIgnoreUnTexteQuiNEstPasDuJson() {
        assertThat(listener.parser("texte quelconque")).isNull();
    }

    @Test
    void idDepuisTopic() {
        assertThat(listener.idDepuisTopic("meteo/capteur/C01/data")).isEqualTo("C01");
        assertThat(listener.idDepuisTopic("autre/topic")).isNull();
        assertThat(listener.idDepuisTopic(null)).isNull();
    }
}

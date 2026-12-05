package fr.epi.stationmeteo.mqtt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.epi.stationmeteo.service.MesureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Test unitaire : sans Spring, sans broker, sans base de donnees. */
class MesureMqttListenerTest {

    private MesureService mesureService;
    private MesureMqttListener listener;

    @BeforeEach
    void init() {
        mesureService = mock(MesureService.class);
        listener = new MesureMqttListener(new ObjectMapper(), new MqttConsole(), mesureService);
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
    void messageValideEstEnregistre() {
        listener.traiter("meteo/capteur/C01/data", "{\"sensorId\":\"C01\",\"temperature\":22.5,\"humidity\":65}");

        verify(mesureService).enregistrer("C01", 22.5, 65.0);
    }

    @Test
    void sensorIdAbsentEstLuDansLeTopic() {
        listener.traiter("meteo/capteur/C02/data", "{\"temperature\":19.8,\"humidity\":70}");

        verify(mesureService).enregistrer("C02", 19.8, 70.0);
    }

    @Test
    void messageIncompletEstIgnore() {
        listener.traiter("meteo/capteur/C01/data", "{\"sensorId\":\"C01\",\"temperature\":22.5}");

        verify(mesureService, never()).enregistrer(any(), any(), any());
    }

    @Test
    void jsonIllisibleNeCasseRien() {
        listener.traiter("meteo/capteur/C01/data", "{pas du json");

        verify(mesureService, never()).enregistrer(any(), any(), any());
    }

    @Test
    void idDepuisTopic() {
        assertThat(listener.idDepuisTopic("meteo/capteur/C01/data")).isEqualTo("C01");
        assertThat(listener.idDepuisTopic("autre/topic")).isNull();
        assertThat(listener.idDepuisTopic(null)).isNull();
    }
}

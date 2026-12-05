package fr.epi.stationmeteo.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import fr.epi.stationmeteo.service.MesureEnregistree;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/** Test unitaire de la diffusion STOMP : sans Spring, sans navigateur. */
class MesureDiffuseurTest {

    private SimpMessagingTemplate messagerie;
    private MesureDiffuseur diffuseur;

    @BeforeEach
    void init() {
        messagerie = mock(SimpMessagingTemplate.class);
        diffuseur = new MesureDiffuseur(messagerie);
    }

    private MesureEnregistree mesure() {
        return new MesureEnregistree("C01", 22.5, 65.0, LocalDateTime.of(2026, 12, 5, 10, 30, 0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void uneMesureEstPousseeSurLeSujetMesures() {
        diffuseur.surMesure(mesure());

        ArgumentCaptor<Object> corps = ArgumentCaptor.forClass(Object.class);
        verify(messagerie).convertAndSend(eq("/topic/mesures"), corps.capture());
        Map<String, Object> envoye = (Map<String, Object>) corps.getValue();
        assertThat(envoye).containsEntry("capteurId", "C01")
                .containsEntry("temperature", 22.5)
                .containsEntry("humidite", 65.0);
    }

    @Test
    void uneErreurDEnvoiNeCasseRien() {
        doThrow(new IllegalStateException("broker arrete"))
                .when(messagerie).convertAndSend(eq("/topic/mesures"), org.mockito.ArgumentMatchers.<Object>any());

        diffuseur.surMesure(mesure()); // ne doit pas lever d'exception
    }
}

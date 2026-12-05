package fr.epi.stationmeteo.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import fr.epi.stationmeteo.service.CapteurService;
import fr.epi.stationmeteo.service.IdentifiantDejaUtiliseException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Verifie la validation des formulaires sans demarrer toute l'application. */
@WebMvcTest(CapteurController.class)
class CapteurControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CapteurService capteurService;

    @Test
    void formulaireVideAfficheLesErreursDeValidation() throws Exception {
        mockMvc.perform(post("/capteurs")
                        .param("id", "")
                        .param("nom", "")
                        .param("type", "Temp/Hum")
                        .param("emplacement", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("capteurs/formulaire"))
                .andExpect(model().attributeHasFieldErrors("capteur", "id", "nom", "emplacement"));
    }

    @Test
    void identifiantAvecCaracteresInterditsEstRefuse() throws Exception {
        mockMvc.perform(post("/capteurs")
                        .param("id", "C 01 !")
                        .param("nom", "Capteur")
                        .param("type", "Temp/Hum")
                        .param("emplacement", "Serre A1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("capteur", "id"));
    }

    @Test
    void identifiantDuplique() throws Exception {
        when(capteurService.creer(any(), any(), any(), any(), anyBoolean()))
                .thenThrow(new IdentifiantDejaUtiliseException("C01"));

        mockMvc.perform(post("/capteurs")
                        .param("id", "C01")
                        .param("nom", "Capteur")
                        .param("type", "Temp/Hum")
                        .param("emplacement", "Serre A1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("capteur", "id"));
    }

    @Test
    void formulaireValideRedirigeVersLaListe() throws Exception {
        mockMvc.perform(post("/capteurs")
                        .param("id", "C01")
                        .param("nom", "Capteur Serre")
                        .param("type", "Temp/Hum")
                        .param("emplacement", "Serre A1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/capteurs"));
    }
}

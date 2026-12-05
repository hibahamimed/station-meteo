package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.domain.Mesure;
import fr.epi.stationmeteo.service.CapteurService;
import fr.epi.stationmeteo.service.MesureService;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Ecran « Historique » : mesures filtrables par capteur et par periode, paginees. */
@Controller
public class HistoriqueController {

    private static final int TAILLE_PAGE = 10;

    private final MesureService mesureService;
    private final CapteurService capteurService;

    public HistoriqueController(MesureService mesureService, CapteurService capteurService) {
        this.mesureService = mesureService;
        this.capteurService = capteurService;
    }

    @GetMapping("/historique")
    public String historique(
            @RequestParam(defaultValue = "") String capteurId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Mesure> mesures = mesureService.rechercher(
                capteurId, debut, fin, PageRequest.of(Math.max(page, 0), TAILLE_PAGE));

        model.addAttribute("mesures", mesures);
        model.addAttribute("capteurs", capteurService.listerTous());
        model.addAttribute("capteurId", capteurId);
        model.addAttribute("debut", debut != null ? debut.toString() : "");
        model.addAttribute("fin", fin != null ? fin.toString() : "");
        return "historique/liste";
    }
}

package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.config.MessageAccueil;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MessageAccueil messageAccueil;

    public HomeController(MessageAccueil messageAccueil) {
        this.messageAccueil = messageAccueil;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("station", messageAccueil.getStationInfo());
        model.addAttribute("message", messageAccueil.getTexte());
        model.addAttribute("maintenant", LocalDateTime.now());
        return "index";
    }
}

package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.config.MessageAccueil;
import fr.epi.stationmeteo.mqtt.MqttStatus;
import fr.epi.stationmeteo.service.CapteurService;
import fr.epi.stationmeteo.service.MesureService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MessageAccueil messageAccueil;
    private final MqttStatus mqttStatus;
    private final CapteurService capteurService;
    private final MesureService mesureService;

    public HomeController(MessageAccueil messageAccueil, MqttStatus mqttStatus,
                          CapteurService capteurService, MesureService mesureService) {
        this.messageAccueil = messageAccueil;
        this.mqttStatus = mqttStatus;
        this.capteurService = capteurService;
        this.mesureService = mesureService;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("station", messageAccueil.getStationInfo());
        model.addAttribute("message", messageAccueil.getTexte());
        model.addAttribute("maintenant", LocalDateTime.now());
        model.addAttribute("brokerConnecte", mqttStatus.isConnecte());
        model.addAttribute("brokerUrl", mqttStatus.getBrokerUrl());
        model.addAttribute("nbCapteurs", capteurService.compter());
        model.addAttribute("nbCapteursActifs", capteurService.compterActifs());
        model.addAttribute("nbMesures", mesureService.compter());
        return "index";
    }
}

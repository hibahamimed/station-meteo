package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.config.MessageAccueil;
import fr.epi.stationmeteo.mqtt.MqttStatus;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MessageAccueil messageAccueil;
    private final MqttStatus mqttStatus;

    public HomeController(MessageAccueil messageAccueil, MqttStatus mqttStatus) {
        this.messageAccueil = messageAccueil;
        this.mqttStatus = mqttStatus;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("station", messageAccueil.getStationInfo());
        model.addAttribute("message", messageAccueil.getTexte());
        model.addAttribute("maintenant", LocalDateTime.now());
        model.addAttribute("brokerConnecte", mqttStatus.isConnecte());
        model.addAttribute("brokerUrl", mqttStatus.getBrokerUrl());
        return "index";
    }
}

package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.mqtt.MqttConsole;
import fr.epi.stationmeteo.mqtt.MqttStatus;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Ecran « Console MQTT » : trames brutes, rafraichies toutes les 2 s par le navigateur. */
@Controller
@RequestMapping("/mqtt")
public class MqttConsoleController {

    private final MqttConsole console;
    private final MqttStatus mqttStatus;

    public MqttConsoleController(MqttConsole console, MqttStatus mqttStatus) {
        this.console = console;
        this.mqttStatus = mqttStatus;
    }

    @GetMapping
    public String console(Model model) {
        model.addAttribute("lignes", console.lignes());
        model.addAttribute("brokerConnecte", mqttStatus.isConnecte());
        return "mqtt/console";
    }

    @GetMapping("/lignes")
    @ResponseBody
    public List<String> lignes() {
        return console.lignes();
    }

    @PostMapping("/effacer")
    public String effacer() {
        console.effacer();
        return "redirect:/mqtt";
    }
}

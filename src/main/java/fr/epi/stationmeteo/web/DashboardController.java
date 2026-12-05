package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.domain.Mesure;
import fr.epi.stationmeteo.service.MesureService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Ecran 5 : dashboard temps reel. Il demarre avec les 30 dernieres mesures, puis STOMP prend le relais. */
@Controller
public class DashboardController {

    private static final int NB_POINTS_INITIAUX = 30;

    private final MesureService mesureService;

    public DashboardController(MesureService mesureService) {
        this.mesureService = mesureService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Map<String, Object>> initiales = new ArrayList<>();
        for (Mesure m : mesureService.rechercher("", null, null, PageRequest.of(0, NB_POINTS_INITIAUX))) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("capteurId", m.getCapteur().getId());
            point.put("temperature", m.getTemperature());
            point.put("humidite", m.getHumidite());
            point.put("horodatage", m.getHorodatage().toString());
            initiales.add(point);
        }
        Collections.reverse(initiales); // les plus anciennes d'abord
        model.addAttribute("mesuresInitiales", initiales);
        return "dashboard/tableau";
    }
}

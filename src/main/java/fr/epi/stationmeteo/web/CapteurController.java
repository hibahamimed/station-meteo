package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.service.CapteurService;
import fr.epi.stationmeteo.service.IdentifiantDejaUtiliseException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/capteurs")
public class CapteurController {

    private static final String VUE_FORMULAIRE = "capteurs/formulaire";

    private final CapteurService capteurService;

    public CapteurController(CapteurService capteurService) {
        this.capteurService = capteurService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("capteurs", capteurService.listerTous());
        return "capteurs/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("capteur", new CapteurForm());
        model.addAttribute("modeEdition", false);
        return VUE_FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("capteur") CapteurForm form,
                        BindingResult bindingResult, Model model,
                        RedirectAttributes redirectAttributes) {
        model.addAttribute("modeEdition", false);
        if (bindingResult.hasErrors()) {
            return VUE_FORMULAIRE;
        }
        try {
            capteurService.creer(form.getId(), form.getNom(), form.getType(),
                    form.getEmplacement(), form.isActif());
            redirectAttributes.addFlashAttribute("succes", "Capteur " + form.getId() + " créé.");
        } catch (IdentifiantDejaUtiliseException e) {
            bindingResult.rejectValue("id", "duplicate", e.getMessage());
            return VUE_FORMULAIRE;
        }
        return "redirect:/capteurs";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireEdition(@PathVariable String id, Model model) {
        model.addAttribute("capteur", CapteurForm.depuis(capteurService.obtenir(id)));
        model.addAttribute("modeEdition", true);
        return VUE_FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable String id,
                           @Valid @ModelAttribute("capteur") CapteurForm form,
                           BindingResult bindingResult, Model model,
                           RedirectAttributes redirectAttributes) {
        form.setId(id);
        model.addAttribute("modeEdition", true);
        if (bindingResult.hasErrors()) {
            return VUE_FORMULAIRE;
        }
        capteurService.modifier(id, form.getNom(), form.getType(), form.getEmplacement(), form.isActif());
        redirectAttributes.addFlashAttribute("succes", "Capteur " + id + " modifié.");
        return "redirect:/capteurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, RedirectAttributes redirectAttributes) {
        capteurService.supprimer(id);
        redirectAttributes.addFlashAttribute("succes", "Capteur " + id + " supprimé.");
        return "redirect:/capteurs";
    }
}

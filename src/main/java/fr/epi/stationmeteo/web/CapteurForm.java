package fr.epi.stationmeteo.web;

import fr.epi.stationmeteo.domain.Capteur;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CapteurForm {

    @NotBlank(message = "L'identifiant est obligatoire.")
    @Size(max = 30, message = "30 caractères maximum.")
    @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "Lettres, chiffres, tiret et underscore uniquement (ex. C01).")
    private String id;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String nom;

    @NotBlank(message = "Le type est obligatoire.")
    private String type = "Temp/Hum";

    @NotBlank(message = "L'emplacement est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String emplacement;

    private boolean actif = true;

    public static CapteurForm depuis(Capteur capteur) {
        CapteurForm form = new CapteurForm();
        form.id = capteur.getId();
        form.nom = capteur.getNom();
        form.type = capteur.getType();
        form.emplacement = capteur.getEmplacement().getNom();
        form.actif = capteur.isActif();
        return form;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEmplacement() {
        return emplacement;
    }

    public void setEmplacement(String emplacement) {
        this.emplacement = emplacement;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

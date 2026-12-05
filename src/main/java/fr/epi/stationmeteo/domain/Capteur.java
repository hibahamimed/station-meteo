package fr.epi.stationmeteo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Capteur {

    @Id
    @Column(length = 30)
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String type;

    private boolean actif = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    protected Capteur() {
        // requis par JPA
    }

    public Capteur(String id, String nom, String type, boolean actif, Emplacement emplacement) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.actif = actif;
        this.emplacement = emplacement;
    }

    public String getId() {
        return id;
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

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Emplacement getEmplacement() {
        return emplacement;
    }

    public void setEmplacement(Emplacement emplacement) {
        this.emplacement = emplacement;
    }
}
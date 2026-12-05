package fr.epi.stationmeteo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Une telemesure horodatee, creee a chaque message MQTT valide. */
@Entity
public class Mesure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime horodatage;

    private Double temperature;

    private Double humidite;

    @ManyToOne(optional = false)
    @JoinColumn(name = "capteur_id")
    private Capteur capteur;

    protected Mesure() {
        // requis par JPA
    }

    public Mesure(Capteur capteur, LocalDateTime horodatage, Double temperature, Double humidite) {
        this.capteur = capteur;
        this.horodatage = horodatage;
        this.temperature = temperature;
        this.humidite = humidite;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getHorodatage() {
        return horodatage;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Double getHumidite() {
        return humidite;
    }

    public Capteur getCapteur() {
        return capteur;
    }
}

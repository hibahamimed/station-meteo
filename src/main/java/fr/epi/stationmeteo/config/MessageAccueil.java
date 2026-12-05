package fr.epi.stationmeteo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

public class MessageAccueil {

    private static final Logger log = LoggerFactory.getLogger(MessageAccueil.class);

    private StationInfo stationInfo;
    private String texte;

    @Autowired
    public void setStationInfo(StationInfo stationInfo) {
        this.stationInfo = stationInfo;
        log.info("[BEAN] MessageAccueil : StationInfo injecté par setter ({})", stationInfo.getNom());
    }

    @Value("${station.message-bienvenue}")
    public void setTexte(String texte) {
        this.texte = texte;
        log.info("[BEAN] MessageAccueil : texte injecté par setter");
    }

    public StationInfo getStationInfo() {
        return stationInfo;
    }

    public String getTexte() {
        return texte;
    }
}
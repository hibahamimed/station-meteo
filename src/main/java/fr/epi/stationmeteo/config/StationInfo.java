package fr.epi.stationmeteo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StationInfo {

    private static final Logger log = LoggerFactory.getLogger(StationInfo.class);

    private final String nom;
    private final String version;

    public StationInfo(String nom, String version) {
        this.nom = nom;
        this.version = version;
        log.info("[BEAN] StationInfo créé (injection par constructeur) : {} v{}", nom, version);
    }

    public String getNom() {
        return nom;
    }

    public String getVersion() {
        return version;
    }
}
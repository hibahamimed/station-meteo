package fr.epi.stationmeteo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public StationInfo stationInfo(@Value("${station.nom}") String nom,
                                   @Value("${station.version}") String version) {
        return new StationInfo(nom, version);
    }

    @Bean
    public MessageAccueil messageAccueil() {
        return new MessageAccueil();
    }
}
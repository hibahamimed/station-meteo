package fr.epi.stationmeteo.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CapteurIntrouvableException extends RuntimeException {

    public CapteurIntrouvableException(String id) {
        super("Capteur introuvable : " + id);
    }
}

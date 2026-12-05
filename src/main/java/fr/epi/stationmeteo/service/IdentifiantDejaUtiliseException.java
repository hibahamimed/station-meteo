package fr.epi.stationmeteo.service;

public class IdentifiantDejaUtiliseException extends RuntimeException {

    public IdentifiantDejaUtiliseException(String identifiant) {
        super("L'identifiant « " + identifiant + " » est déjà utilisé par un autre capteur.");
    }
}

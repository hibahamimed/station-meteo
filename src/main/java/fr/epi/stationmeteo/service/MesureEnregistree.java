package fr.epi.stationmeteo.service;

import java.time.LocalDateTime;

/** Evenement Spring publie apres chaque mesure enregistree : le WebSocket l'ecoute pour la diffuser. */
public record MesureEnregistree(String capteurId, Double temperature, Double humidite,
                                LocalDateTime horodatage) {
}

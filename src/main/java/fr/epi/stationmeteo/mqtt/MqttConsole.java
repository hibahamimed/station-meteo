package fr.epi.stationmeteo.mqtt;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.springframework.stereotype.Component;

/** Memorise les derniers messages recus pour l'ecran « Console MQTT ». */
@Component
public class MqttConsole {

    private static final int MAX_LIGNES = 200;
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Deque<String> lignes = new ArrayDeque<>();

    public synchronized void ajouterInfo(String texte) {
        ajouter("[INFO] " + texte);
    }

    public synchronized void ajouterMessage(String topic, String payload) {
        ajouter("[MQTT RECU] " + LocalTime.now().format(HEURE) + " -> Topic: " + topic
                + "  Payload: " + payload);
    }

    public synchronized List<String> lignes() {
        return new ArrayList<>(lignes);
    }

    public synchronized void effacer() {
        lignes.clear();
    }

    private void ajouter(String ligne) {
        lignes.addLast(ligne);
        while (lignes.size() > MAX_LIGNES) {
            lignes.removeFirst();
        }
    }
}

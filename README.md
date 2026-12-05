# Station Météo Connectée — Projet fil rouge (Spring Boot / MQTT / JPA)

Plateforme de supervision environnementale : gestion d'un parc de capteurs depuis une interface web,
ingestion de télémesures via **MQTT** (Eclipse Mosquitto), persistance dans **PostgreSQL**
(Spring Data JPA) et consultation de l'historique.

```
Simulateur Python ──publish──▶ Mosquitto ──subscribe──▶ Spring Boot ──persist──▶ PostgreSQL
 (meteo/capteur/C01/data)       (port 1883)             (listener MQTT)           (table mesure)
                                                              │
                                                              └──WebSocket STOMP──▶ navigateur (Chart.js)
```

Périmètre : étapes 1 à 4 (obligatoires) et étape 5 facultative (dashboard temps réel : WebSocket STOMP + Chart.js).

## 1. Prérequis

| Outil | Version | Rôle |
|---|---|---|
| JDK | 17 ou plus | compilation et exécution (projet cible Java 17) |
| Maven | 3.9+ (ou Eclipse avec m2e) | build |
| Git | récent | versionnement |
| Mosquitto | 2.x | broker MQTT (port 1883) |
| PostgreSQL | 14+ | base de données |
| Python 3 + `paho-mqtt` | 3.9+ | simulateur (`pip install paho-mqtt`) |

Versions du cursus : **Spring Boot 3.5.16**, **Java 17**.

## 2. Broker MQTT (Mosquitto)

Windows : installeur sur <https://mosquitto.org/download/>, puis dans une invite de commandes
**administrateur** : `net start mosquitto`. Si `mosquitto_pub` n'est pas reconnu, ajouter
`C:\Program Files\mosquitto` à la variable d'environnement `PATH` (ou, dans la fenêtre courante :
`set "PATH=%PATH%;C:\Program Files\mosquitto"`).

Linux : `sudo apt-get install mosquitto mosquitto-clients && sudo systemctl enable --now mosquitto`.

Vérification (deux terminaux) :

```
mosquitto_sub -h localhost -t "meteo/capteur/+/data"
mosquitto_pub -h localhost -t meteo/capteur/C01/data -m "bonjour"
```

Paramètres côté application (`application.yml`, bloc `station.mqtt`) : `broker-url: tcp://localhost:1883`,
`topic: meteo/capteur/+/data`, `qos: 1`, `client-id: station-meteo-backend`.

## 3. Base de données (PostgreSQL)

Créer l'utilisateur et la base (via `psql -U postgres` ou pgAdmin) :

```sql
CREATE USER stationmeteo WITH PASSWORD 'stationmeteo';
CREATE DATABASE stationmeteo OWNER stationmeteo;
```

Les tables `emplacement`, `capteur` et `mesure` sont créées automatiquement au premier démarrage
(`spring.jpa.hibernate.ddl-auto: update`). L'URL, l'utilisateur et le mot de passe se règlent dans
`application.yml` (bloc `spring.datasource`).

Pour MySQL : remplacer la dépendance `postgresql` par `mysql-connector-j` dans `pom.xml` et l'URL par
`jdbc:mysql://localhost:3306/stationmeteo`.

**Essai rapide sans PostgreSQL** : le profil `h2` utilise une base en mémoire (données perdues à l'arrêt) :
`-Dspring.profiles.active=h2` (Eclipse : *Run Configurations > Arguments > VM arguments*) ou
`mvn spring-boot:run -Dspring-boot.run.profiles=h2`.

## 4. Lancer l'application

PostgreSQL et Mosquitto démarrés, puis :

```
mvn spring-boot:run
```

(ou, dans Eclipse : clic droit sur `StationMeteoApplication.java` > *Run As > Java Application*).
Ouvrir <http://localhost:8081>. Les logs de démarrage doivent contenir :

```
[BEAN] StationInfo créé (injection par constructeur) : StationMeteo-Backend v1.0.0
[BEAN] MessageAccueil : StationInfo injecté par setter (StationMeteo-Backend)
[MQTT] Connexion au broker reussie (tcp://localhost:1883), abonne au topic meteo/capteur/+/data
```

Si Mosquitto est éteint, l'application démarre quand même et réessaie de se connecter ; le badge
« Non connecté » de l'accueil repasse au vert dès que le broker est disponible.

## 5. Tests

```
mvn test
```

Ils n'ont besoin ni de PostgreSQL ni de Mosquitto (base H2 en mémoire) : décodage des messages MQTT,
règle d'unicité de l'identifiant, persistance et filtres de l'historique, validation des formulaires,
injection des deux beans de l'étape 1.

## 6. Scénario de test de bout en bout

1. **Déclarer un capteur** : <http://localhost:8081/capteurs> → « + Ajouter un Capteur » :
   identifiant `C01` (**majuscules** : l'identifiant est sensible à la casse), nom `Capteur Serre`,
   type `Temp/Hum`, emplacement `Serre A1`.
2. **Publier une télémesure** (invite de commandes Windows) :
   ```
   mosquitto_pub -h localhost -t meteo/capteur/C01/data -q 1 -m "{\"sensorId\":\"C01\",\"temperature\":22.5,\"humidity\":65}"
   ```
   Linux / macOS : `-m '{"sensorId":"C01","temperature":22.5,"humidity":65}'`.
   Le message apparaît dans les logs et dans l'écran **Console MQTT** (<http://localhost:8081/mqtt>).
3. **Vérifier la persistance** :
   ```
   psql -U stationmeteo -d stationmeteo -c "SELECT * FROM mesure WHERE capteur_id = 'C01' ORDER BY horodatage DESC LIMIT 1;"
   ```
   La mesure est aussi visible dans l'écran **Historique** (filtres par capteur et par période, pagination).
4. **Flux continu** (déclarer d'abord `C01` et `C02`) :
   ```
   pip install paho-mqtt
   python simulateur/simulateur_mqtt.py              # C01 et C02, 10 tours
   python simulateur/simulateur_mqtt.py --tours 0    # sans fin (Ctrl+C pour arrêter)
   ```

## 7. Critères d'acceptation

| Étape | Critère | Où le vérifier |
|---|---|---|
| 1 | Démarrage sans erreur | console |
| 1 | 2 beans explicites : constructeur + setter | `config/AppConfig`, `StationInfo`, `MessageAccueil`, logs `[BEAN]` |
| 1 | Page `/` dynamique (date et heure, statut du broker, compteurs) | `HomeController`, `templates/index.html` |
| 2 | CRUD complet des capteurs | `/capteurs` |
| 2 | ≥ 2 règles de validation avec message dans le formulaire | `CapteurForm` + unicité dans `CapteurService` |
| 3 | Mosquitto répond à `mosquitto_pub` / `mosquitto_sub` | § 2 |
| 3 | Log de connexion au broker et message reçu en console | `MqttStatus`, `MesureMqttListener`, `/mqtt` |
| 4 | Chaque message MQTT valide est persisté | `MesureService.enregistrer`, requête SQL § 6 |
| 4 | Requêtes personnalisées (par capteur / par période) | `MesureRepository`, `/historique` |

## 8. Architecture du code

```
src/main/java/fr/epi/stationmeteo
├── config/       AppConfig, StationInfo, MessageAccueil (étape 1) · MqttProperties, MqttConfig (étape 3) · WebSocketConfig (étape 5)
├── domain/       Emplacement, Capteur (id String saisi), Mesure       ← entités JPA
├── repository/   CapteurRepository, EmplacementRepository, MesureRepository   ← Spring Data JPA
├── service/      CapteurService, MesureService, exceptions métier     ← règles métier
├── web/          HomeController, CapteurController (+ CapteurForm), MqttConsoleController, HistoriqueController,
│                 DashboardController, MesureDiffuseur (étape 5)
└── mqtt/         MesureMqttListener, MesureMessage (DTO), MqttConsole, MqttStatus
simulateur/simulateur_mqtt.py   capteurs simulés (hors Maven)
```

Principes appliqués :

- **Couches** : contrôleur → service → repository ; chaque couche ne connaît que celle du dessous.
- **Injection par constructeur** partout, sauf `MessageAccueil` (setter, exigé par l'étape 1).
- **Règle de forme → annotation** (`@NotBlank`, `@Size`, `@Pattern`) ; **règle d'état → service**
  (unicité de l'identifiant : `IdentifiantDejaUtiliseException` puis `rejectValue` dans le contrôleur).
- **Post-Redirect-Get** après chaque création, modification ou suppression ; suppression en `POST`.
- **MQTT découplé** : adaptateur (transport) → canal `mesuresChannel` → `@ServiceActivator` (métier).
  Le listener ne laisse jamais remonter d'exception : message illisible, incomplet ou capteur inconnu
  → simple `WARN`, l'écoute continue.
- Un capteur doit être **déclaré avant** d'envoyer ses mesures (sinon elles sont ignorées, avec un log).
  La suppression d'un capteur supprime aussi son historique.

## 9. Dépannage

| Symptôme | Cause probable |
|---|---|
| `Port 8081 was already in use` | une ancienne instance tourne encore : `netstat -ano \| findstr :8081` puis `taskkill /PID <PID> /F` |
| `Connection refused` / `password authentication failed` au démarrage | PostgreSQL éteint ou identifiants incorrects dans `application.yml` |
| Badge « Non connecté » | Mosquitto éteint (`net start mosquitto`) |
| Aucun message reçu | topic mal orthographié (`meteo/capteur/<ID>/data`) |
| `Capteur inconnu « C01 »` dans les logs | capteur non créé dans l'écran Capteurs (attention à la casse) |
| Boucle `Lost connection` | deux applications avec le même `client-id` : n'en lancer qu'une |
| `Could not resolve placeholder` | mauvaise indentation de `application.yml` (espaces, jamais de tabulations) |

## 10. Étape 5 (bonus) : dashboard temps réel (WebSocket STOMP + Chart.js)

Écran 5 : <http://localhost:8081/dashboard>. Il affiche une carte par capteur (dernières valeurs) et deux courbes
Chart.js (température, humidité). La page démarre avec les 30 dernières mesures, puis chaque nouvelle mesure arrive
**sans recharger la page**.

Chemin d'une mesure : listener MQTT → `MesureService.enregistrer` (base) → événement Spring `MesureEnregistree`
→ `MesureDiffuseur` (`SimpMessagingTemplate`) → sujet STOMP `/topic/mesures` → navigateur (`@stomp/stompjs`) → Chart.js.

- Configuration : `WebSocketConfig` (`@EnableWebSocketMessageBroker`, point d'entrée `ws://localhost:8081/ws`, courtier simple `/topic`).
- Le service **publie un événement** au lieu d'appeler le WebSocket : la couche métier ne connaît pas STOMP.
- `MesureDiffuseur` ne laisse jamais remonter d'exception (une page fermée ne doit pas annuler l'enregistrement).
- Le client se reconnecte seul après 3 s ; le badge passe au vert (« STOMP : connecté »).
- La connexion est visible dans la console développeur du navigateur (F12) : `[STOMP] connecte, abonnement a /topic/mesures`.

Démonstration : ouvrir `/dashboard`, puis publier un message MQTT (ou lancer `python simulateur\simulateur_mqtt.py --tours 0`).

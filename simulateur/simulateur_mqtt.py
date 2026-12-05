#!/usr/bin/env python3
"""Simulateur de capteurs : publie des telemesures JSON sur le broker MQTT.

Format publie (identique a celui attendu par le backend Spring Boot) :
    topic   : meteo/capteur/<ID>/data
    message : {"sensorId": "C01", "temperature": 22.5, "humidity": 65}

Prerequis : pip install paho-mqtt
Exemples  :
    python simulateur_mqtt.py                          # C01 et C02, 10 tours, 1 tour/s
    python simulateur_mqtt.py --capteurs C01 --tours 0 # C01 sans fin (Ctrl+C pour arreter)

Etape 4 : un capteur doit d'abord etre declare dans l'ecran Capteurs, sinon le
backend ignore ses mesures.
"""

import argparse
import json
import random
import time

import paho.mqtt.publish as publish


def mesure_aleatoire(capteur_id, base):
    """Fabrique une mesure realiste qui varie doucement autour d'une valeur de base."""
    base["temperature"] = round(base["temperature"] + random.uniform(-0.5, 0.5), 1)
    base["humidity"] = max(0, min(100, round(base["humidity"] + random.uniform(-2, 2))))
    return {
        "sensorId": capteur_id,
        "temperature": base["temperature"],
        "humidity": base["humidity"],
    }


def main():
    parser = argparse.ArgumentParser(description="Simulateur de capteurs MQTT")
    parser.add_argument("--hote", default="localhost", help="adresse du broker (defaut : localhost)")
    parser.add_argument("--port", type=int, default=1883, help="port du broker (defaut : 1883)")
    parser.add_argument("--capteurs", nargs="+", default=["C01", "C02"], help="identifiants des capteurs")
    parser.add_argument("--tours", type=int, default=10, help="nombre de tours (0 = infini)")
    parser.add_argument("--intervalle", type=float, default=1.0, help="secondes entre deux tours")
    args = parser.parse_args()

    etat = {c: {"temperature": random.uniform(18, 26), "humidity": random.randint(50, 75)}
            for c in args.capteurs}

    tour = 0
    try:
        while args.tours == 0 or tour < args.tours:
            for capteur_id in args.capteurs:
                topic = f"meteo/capteur/{capteur_id}/data"
                payload = json.dumps(mesure_aleatoire(capteur_id, etat[capteur_id]))
                publish.single(topic, payload=payload, qos=1, hostname=args.hote, port=args.port)
                print(f"Publie sur {topic} : {payload}")
            tour += 1
            time.sleep(args.intervalle)
    except KeyboardInterrupt:
        print("Arret du simulateur.")


if __name__ == "__main__":
    main()

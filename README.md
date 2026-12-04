# R5.A.08 - Architecture à évènements

## Architecture

| Microservice | Rôle |
|---|---|
| `api-gateway` | Point d'entrée HTTP (Spring Cloud Gateway) |
| `ms-user` | Gestion des utilisateurs (REST + serveur gRPC) |
| `ms-location` | Enregistrement des localisations GPS en base ; producteur des événements `user.location.updated` |
| `ms-proximity-detection` | Consomme les positions, garde en mémoire la dernière position de chaque utilisateur, lit les règles dans Redis, calcule les distances et publie les violations |
| `ms-notification` | Consomme les violations et envoie un email à l'administrateur |
| `kafka` | Broker, données stockées dans le volume `kafka-data` |
| `redis` | Stockage des règles d'éloignement, stockées dans le volume `redis-data` |
| `mailpit` | Faux serveur SMTP qui capture les emails, interface sur http://localhost:8025 |

### Topics Kafka

| Topic | Producteur | Consommateur | Exemple de message |
|---|---|---|---|
| `user.location.updated` | ms-location | ms-proximity-detection | `{"userId":"123","latitude":47.2184,"longitude":-1.5536,"timestamp":"2026-01-10T10:15:30Z"}` |
| `proximity.violation.detected` | ms-proximity-detection | ms-notification | `{"userId":"123","otherUserId":"456","distance":85,"threshold":100,"timestamp":"2026-01-10T10:15:31Z"}` |

Les topics sont créés explicitement (1 partition, facteur de réplication 1) par `start.sh`. La clé des messages est le `userId`, ce qui garde ordonnés les messages d'un même utilisateur.

### Règles d'éloignement (Redis)

```
restricted:users:{userId}                     Set    : utilisateurs dont {userId} doit rester éloigné
restricted:threshold:{userId}:{otherUserId}   String : distance minimale en mètres
```

Une règle est contrôlée quand l'utilisateur qui la porte se déplace. Pour que le déplacement de l'un **ou** de l'autre soit contrôlé, on l'enregistre dans les deux sens (le seuil peut n'être défini que dans un sens) :

```bash
docker exec -it redis redis-cli
SADD restricted:users:1 2
SADD restricted:users:2 1
SET  restricted:threshold:1:2 500
```

## Lancement

Prérequis : Docker et Docker Compose.

```bash
./start.sh
```

Le script construit et démarre tous les conteneurs, attend Kafka, crée les deux topics, puis pose une règle de test (utilisateurs 1 et 2 à au moins 500 m).

- API Gateway : http://localhost:8079
- Emails reçus (Mailpit) : http://localhost:8025
- Violations en direct sur Kafka : `./violations.sh`

### Utiliser un vrai serveur SMTP

Par défaut les emails partent vers Mailpit. Pour Mailtrap, Gmail, etc., créer un fichier `.env` à la racine qui contient :
```
SMTP_HOST=sandbox.smtp.mailtrap.io
SMTP_PORT=587
SMTP_USERNAME=...
SMTP_PASSWORD=...
SMTP_AUTH=true
SMTP_STARTTLS=true
ADMIN_EMAIL=admin@exemple.fr
```
puis relancer `docker compose up -d ms-notification`.

## Tester la chaîne

1. Créer deux utilisateurs (ids 1 et 2) puis leur poster deux localisations proches via la gateway (voir `POSTMAN-TESTS.md`).
2. Une violation apparaît dans `./violations.sh` et un email arrive dans Mailpit.

Pour tester la détection et la notification indépendamment de MS-Location, on peut publier les positions à la main :

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server kafka:9092 --topic user.location.updated
{"userId":"1","latitude":47.2184,"longitude":-1.5536,"timestamp":"2026-01-10T10:15:30Z"}
{"userId":"2","latitude":47.2190,"longitude":-1.5540,"timestamp":"2026-01-10T10:15:35Z"}
```

Les deux points sont à environ 73 m : la règle des 500 m est violée.

Exemple d'email reçu :

```
Objet : [Alerte] Violation de proximité entre les utilisateurs 2 et 1

Une violation de règle d'éloignement a été détectée.

Utilisateur        : 2
Autre utilisateur  : 1
Distance mesurée   : 73 m
Seuil à respecter  : 500 m
Détectée le        : 19/11/2026 à 10:22:52 CET
```

### Tests unitaires

```bash
cd ms-proximity-detection && mvn test
cd ms-notification && mvn test
```


# TP4 - Architecture Hexagonale
Le fichier `REPONSES.md` se trouve dans `rapports/tp4/REPONSES.md`.

## Comparaison des architectures
Graphe de dépendances de l'architecture initiale :

![Graphe de dépendances](rapports/tp4/graphe_dependances.png)

Après migration à l'architecture hexagonale :

![Schéma d'architecture](rapports/tp4/architecture_hexagonale.png)

## Partie 6
Nous avons ajouté un endpoint REST POST `/proximity/positions` qui reçoit une position en JSON et appelle le même DetectProximityUseCase que le consommateur Kafka.

Comme demandé, cela a été implémenté sans modifier le domaine :
```shell
$ git diff --stat
 api-gateway/src/main/resources/application.yml     |  7 ++++++-
 docker-compose.yml                                 |  7 ++++---
 ms-proximity-detection/pom.xml                     |  5 +++++
 .../adapters/api/kafka/PositionController.java     | 22 ++++++++++++++++++++++
 .../src/main/resources/application.yml             |  3 +++
 6 files changed, 51 insertions(+), 5 deletions(-)
```

Désormais, on peut envoyer une position directement à l'API REST. Si on envoile la même position pour deux utilisateurs qui doivent être séparés de 500m, on reçoit bien une notification sur MailPit :
```shell
$ curl -X POST http://localhost:8085/proximity/positions \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "latitude": 0.0, "longitude": 0.0, "timestamp": "2026-01-10T10:15:30Z"}'

# Même commande mais avec userId=2
$ curl -X POST http://localhost:8085/proximity/positions \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "latitude": 0.0, "longitude": 0.0, "timestamp": "2026-01-10T10:15:30Z"}'
```
Mail reçu dans MailPit :
```
Une violation de règle d'éloignement a été détectée.

Utilisateur        : 2
Autre utilisateur  : 1
Distance mesurée   : 0 m
Seuil à respecter  : 500 m
Détectée le        : 04/12/2026 à 13:15:04 CET
```
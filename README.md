# R5.A.08 — Microservices User / Location + détection de proximité (Kafka, Redis)

Application de suivi de localisation d'utilisateurs, découpée en microservices Spring Boot.
Le TP3 ajoute une chaîne orientée événements pour détecter en quasi temps réel
qu'un utilisateur s'approche trop d'un autre (mesure d'éloignement) et prévenir un administrateur par email.

## Architecture

```
                 HTTP                       gRPC
 client ──► api-gateway ──► ms-location ─────────► ms-user
              :8079             │                    │
                                │ (PostgreSQL)       │ (PostgreSQL)
                                ▼
                     Kafka : user.location.updated
                                │
                                ▼
                     ms-proximity-detection ◄──── Redis (règles d'éloignement)
                                │
                                ▼
                  Kafka : proximity.violation.detected
                                │
                                ▼
                         ms-notification ──SMTP──► Mailpit (ou Mailtrap, Gmail...)
```

| Service | Rôle |
|---|---|
| `api-gateway` | Point d'entrée HTTP (Spring Cloud Gateway), port 8079 |
| `ms-user` | Gestion des utilisateurs (REST + serveur gRPC) |
| `ms-location` | Enregistrement des localisations GPS en base ; producteur des événements `user.location.updated` |
| `ms-proximity-detection` | Consomme les positions, garde en mémoire la dernière position de chaque utilisateur, lit les règles dans Redis, calcule les distances (haversine) et publie les violations |
| `ms-notification` | Consomme les violations et envoie un email à l'administrateur |
| `kafka` | Broker en mode KRaft (sans Zookeeper), données persistées dans le volume `kafka-data` |
| `redis` | Stockage des règles d'éloignement, persisté dans le volume `redis-data` |
| `mailpit` | Faux serveur SMTP pour le développement : capture les emails, interface sur http://localhost:8025 |

Principes respectés :
- **découplage** : MS-Location ne connaît pas ses consommateurs, MS-Proximity-Detection ne connaît pas MS-Notification ; tout passe par Kafka ;
- **encapsulation** : MS-Proximity-Detection n'accède jamais à la base de MS-Location, seulement au topic `user.location.updated` ;
- **événements immuables, règles dynamiques** : Kafka transporte les événements, Redis stocke les règles modifiables à chaud.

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

Par défaut les emails partent vers Mailpit. Pour Mailtrap, Gmail, etc., créer un fichier `.env` à la racine (il est ignoré par git) :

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

## Limites connues

- **Écriture double** : MS-Location écrit en base puis publie sur Kafka ; si l'une des deux opérations échoue, la base et le flux divergent (non traité ici : transactional outbox ou CDC seraient les solutions).
- **Positions en mémoire** : MS-Proximity-Detection perd les dernières positions à son redémarrage (il relit le topic depuis son dernier offset validé).
- **Notifications répétées** : tant que deux utilisateurs restent trop proches, chaque nouvelle position déclenche une violation, donc un email.
- **Sécurité** : Kafka est en PLAINTEXT, sans authentification ni ACL (volontaire à ce stade du TP).

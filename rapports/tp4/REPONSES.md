1. Quel problème l’architecture hexagonale cherche-t-elle à résoudre ? Donnez un exemple de code « non hexagonal » qui illustre ce problème.

Elle cherche à résoudre le couplage entre le domaine et le reste de l'architecture. Contrairement à une architecture classique, le domaine n'a pas de dépendances vers les adaptateurs, ce qui permet de le tester et de le faire évoluer indépendamment. Il définit des ports (interfaces) que les adaptateurs implémentent, et le domaine ne connaît pas les détails de l'implémentation des adaptateurs.


2. Définissez avec vos mots : domaine, port, adaptateur.

Domaine : Partie de l'architecture qui contient la logique métier de l'application. Il ne dépend d'aucun framework ou infrastructure spécifique.

Port : Interface exposée par le domaine pour permettre aux adaptateurs de communiquer avec lui.

Adaptateur : Composant qui implémente un port pour communiquer avec le domaine.


3. Les ports ne jouent pas tous le même rôle : certains permettent à l’extérieur (un utilisateur, un autre système) de solliciter le domaine, d’autres permettent au domaine d’accéder à ce dont il a besoin (stockage, envoi de messages). Pour chacune de ces deux sortes de ports, qui définit l’interface, qui l’implémente, qui l’appelle ? Donnez un exemple de chaque sorte, tiré de la vidéo.

_Vocabulaire_ : selon les auteurs, ces deux sortes de ports s’appellent ports primaires et secondaires, driving et driven, ou encore API et SPI. Dans la suite de ce TP, on parle de ports primaires et secondaires.

Les API sont définis et implémentés par le domaine. Exemple : `AssembleAFleet` dans la vidéo, qui est utilisé par le `Controller`.

Les SPI sont aussi définis par le domaine, mais implémentés par les adaptateurs. Exemple : `StarShipInventory` dans la vidéo, qui est implémenté par le `SWAPIClient` pour accéder à la base de données.


4. Dans quel sens vont les dépendances entre le domaine et les adaptateurs ? Quel principe SOLID cela met-il en œuvre ?

Ce sont toujours les adaptateurs qui dépendent du domaine, et pas l'inverse. Cela met en œuvre le principe de l'inversion des dépendances (Dependency Inversion Principle) du SOLID, qui stipule que les modules de haut niveau ne doivent pas dépendre des modules de bas niveau, mais tous deux doivent dépendre d'abstractions.


5. Comment teste-t-on le domaine dans ce style d’architecture ? Pourquoi ces tests sont-ils rapides et stables ?

On teste le domaine en isolant les ports et en utilisant des mocks pour les adaptateurs. Ces tests sont rapides et stables, car ils n'ont pas besoin de la vraie infrastructure.


6. Relevez deux pratiques montrées dans la vidéo que vous appliquerez dans ce TP, et une
   limite ou un coût de cette architecture.

Pratiques :
- Utilisation de ports pour séparer la logique métier de l'infrastructure.
- Utilisation de mocks pour tester le domaine.

Limites :
- Demande plus de code pour définir toutes les interfaces, ce qui peut demander plus de temps et apporte de la complexité.


## Partie 2
### Exercice 1
Nous avons choisi le microservice MS-proximity-detection pour appliquer l’architecture hexagonale.

### Exercice 2
#### 2.1. Graphe de dépendances

![](graphe_dependances.png)

#### 2.2. Imports des frameworks
Spring Boot et Spring Kafka :
```
kafka/LocationUpdatedListener :
   import org.springframework.kafka.annotation.KafkaListener
   import org.springframework.stereotype.Component
kafka/ViolationPublisher :
   import org.springframework.beans.factory.annotation.Value
   import org.springframework.kafka.core.KafkaTemplate
   import org.springframework.stereotype.Component
MsProximityDetectionApplication :
   import org.springframework.boot.SpringApplication
   import org.springframework.boot.autoconfigure.SpringBootApplication
service/LocationStore :
   import org.springframework.stereotype.Component
service/ProximityDetectionService :
   import org.springframework.stereotype.Service
service/ProximityRuleRepository :
   import org.springframework.data.redis.core.StringRedisTemplate
   import org.springframework.stereotype.Repository
```
Kafka :
```
main/resources/application.yml:
   key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
   value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
   key-serializer: org.apache.kafka.common.serialization.StringSerializer
   value-serializer: org.apache.kafka.common.serialization.StringSerializer
```
Jackson :
```
kafka/LocationUpdatedListener :
   import tools.jackson.core.JacksonException
   import tools.jackson.databind.ObjectMapper
kafka/ViolationPublisher :
   import tools.jackson.databind.ObjectMapper
```

#### 2.3. Les règles métier
Toutes les règles métier sont définies dans le package service, dans les classes `LocationStore` (gestion de la dernière localisation enregistrée) et `ProximityRuleRepository` (règles d'éloignement). Ces classes sont dépendantes de frameworks, notamment pour les annotations Spring, et les règles ne peuvent donc pas être testées sans démarrer ces frameworks.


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
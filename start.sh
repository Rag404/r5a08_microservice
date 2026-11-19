#!/usr/bin/env bash
# Démarre toute la stack et prépare Kafka + Redis.
# Usage : ./start.sh
set -e
cd "$(dirname "$0")"

echo "1/4 Démarrage des conteneurs..."
docker compose up -d --build

echo "2/4 Attente de Kafka..."
until docker exec kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server kafka:9092 >/dev/null 2>&1; do
  sleep 2
done

echo "3/4 Création des topics (ignorée s'ils existent déjà)..."
for topic in user.location.updated proximity.violation.detected; do
  docker exec kafka /opt/kafka/bin/kafka-topics.sh --create --if-not-exists \
    --topic "$topic" --bootstrap-server kafka:9092 \
    --partitions 1 --replication-factor 1 2>/dev/null
done
docker exec kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server kafka:9092

echo "4/4 Règle d'éloignement de test : utilisateurs 1 et 2 à au moins 500 m"
# Format du sujet : Set restricted:users:{id} + String restricted:threshold:{id}:{autreId}
# (règle posée dans les deux sens pour que le déplacement de l'un comme de l'autre soit contrôlé)
docker exec redis redis-cli SADD restricted:users:1 2 >/dev/null
docker exec redis redis-cli SADD restricted:users:2 1 >/dev/null
docker exec redis redis-cli SET restricted:threshold:1:2 500 >/dev/null
docker exec redis redis-cli SET restricted:threshold:2:1 500 >/dev/null

echo
echo "Prêt ! API Gateway : http://localhost:8079"
echo "Voir les violations : ./violations.sh"
echo "Emails reçus (Mailpit) : http://localhost:8025"

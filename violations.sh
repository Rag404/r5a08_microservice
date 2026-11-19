#!/usr/bin/env bash
# Affiche en direct les violations publiées sur Kafka (Ctrl+C pour quitter).
echo "Appuyez sur Ctrl+C pour quitter."
docker exec -it kafka sh -c "/opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:9092 \
  --topic proximity.violation.detected \
  --from-beginning"

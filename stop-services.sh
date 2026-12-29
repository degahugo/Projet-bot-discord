#!/usr/bin/env bash
# Arrête les processus Java qui occupent les ports des micro-services
# (HTTP : 8080 bot-api, 8081 discord-bot, 8082 bot-ai ; débogage : 5005 à 5009).
# PostgreSQL (Docker) n'est pas touché.

PORTS="8080 8081 8082 5005 5006 5007 5008 5009"

for port in $PORTS; do
  for pid in $(ss -ltnpH "sport = :$port" | grep -o 'pid=[0-9]*' | cut -d= -f2 | sort -u); do
    if [ "$(ps -p "$pid" -o comm= 2>/dev/null)" = "java" ]; then
      echo "Port $port : arrêt du processus java $pid"
      kill "$pid"
    fi
  done
done

# Laisse 5 secondes aux processus pour s'arrêter proprement, puis force l'arrêt
sleep 5
for port in $PORTS; do
  for pid in $(ss -ltnpH "sport = :$port" | grep -o 'pid=[0-9]*' | cut -d= -f2 | sort -u); do
    if [ "$(ps -p "$pid" -o comm= 2>/dev/null)" = "java" ]; then
      echo "Port $port : le processus $pid résiste, arrêt forcé"
      kill -9 "$pid"
    fi
  done
done

echo "Ports encore occupés :"
ss -ltnp | grep -E ':(808[0-2]|500[5-9])\b' || echo "  aucun, tout est libre"
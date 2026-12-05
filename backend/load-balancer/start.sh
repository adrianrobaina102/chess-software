#!/usr/bin/env bash
set -e

docker compose up -d --wait

java -jar ../game/target/game-1.0-SNAPSHOT.jar g1 localhost 7070 http://localhost:8500 &
java -jar ../auth-service/target/auth-service-1.0-SNAPSHOT.jar as1 localhost 7071 http://localhost:8500 &
java -jar ../player-service/target/player-service-1.0-SNAPSHOT.jar ps1 localhost 7072 http://localhost:8500 &
java -jar ../match-service/target/match-service-1.0-SNAPSHOT.jar ms1 localhost 7073 http://localhost:8500 &

wait

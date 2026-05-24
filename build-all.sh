#!/bin/bash
set -e

echo "=== Construyendo JARs localmente ==="

SERVICES=("eureka" "gateway" "clientes" "productos" "pedidos" "notificaciones")

for service in "${SERVICES[@]}"; do
    echo "--- Construyendo $service ---"
    cd "$service"
    ./gradlew bootJar --no-daemon
    cd ..
    echo "--- $service listo ---"
    echo ""
done

echo "=== Construyendo imágenes Docker ==="
docker compose build

echo "=== Iniciando contenedores ==="
docker compose up -d

echo "=== LISTO! ==="
echo "Eureka Dashboard: http://localhost:8761"
echo "Gateway: http://localhost:8080"

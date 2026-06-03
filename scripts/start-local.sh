#!/bin/bash
# Start Smart Hospital Platform locally (no Docker required)
# Uses H2 in-memory DB and stubbed Redis/Kafka

set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
PROFILE="-Dspring-boot.run.profiles=local"
JVM_ARGS="-Dspring-boot.run.jvmArguments=-Dnet.bytebuddy.experimental=true"
LOG_DIR="$ROOT/logs"
mkdir -p "$LOG_DIR"

echo "Building project..."
mvn package -DskipTests -q -pl common,api-gateway,auth-service,patient-service,appointment-service,analytics-service,notification-service,pharmacy-service,billing-service -am

start_service() {
  local name=$1
  local dir=$2
  local port=$3
  echo "Starting $name on port $port..."
  (cd "$ROOT" && mvn spring-boot:run -pl "$(basename "$dir")" $PROFILE $JVM_ARGS -Dmaven.test.skip=true -q > "$LOG_DIR/$name.log" 2>&1 &)
  echo $! >> "$LOG_DIR/pids.txt"
}

: > "$LOG_DIR/pids.txt"

start_service "auth-service"       "$ROOT/auth-service"       8081
sleep 8
start_service "patient-service"    "$ROOT/patient-service"    8082
start_service "appointment-service" "$ROOT/appointment-service" 8083
start_service "analytics-service"  "$ROOT/analytics-service"  8087
start_service "api-gateway"        "$ROOT/api-gateway"        8080

echo ""
echo "Services starting (check logs/ folder). Wait ~30 seconds, then:"
echo "  API Gateway:  http://localhost:8080"
echo "  Auth:         http://localhost:8081"
echo ""
echo "Frontend:  cd frontend && npm install && npm run dev"
echo "  UI: http://localhost:5173"
echo ""
echo "Stop all: kill \$(cat logs/pids.txt)"

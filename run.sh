#!/usr/bin/env bash
set -euo pipefail

# Small helper script to build/run the Dropwizard service from the project root.
# Usage: ./run.sh [command]
# Commands:
#   build         - build the project (runs tests)
#   build-fast    - build the project but skip tests (faster)
#   test          - run mvn test
#   run           - run the app (will build if jar missing)
#   run-bg        - run the app in background and write logs to logs/server.log
#   status        - show running PID (if started with run-bg)
#   stop          - stop the background process started with run-bg
#   clean         - run mvn clean
#   help          - show this help

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TARGET_DIR="$ROOT/target"
DEFAULT_CONFIG="$ROOT/config.yml"
# Allow overriding with environment variables
CONFIG="${CONFIG:-$DEFAULT_CONFIG}"
JAVA_OPTS="${JAVA_OPTS:-}"
MVN_ARGS="${MVN_ARGS:-}"

find_jar() {
  # prefer explicit named jar if present, otherwise use newest jar in target/
  if [ -n "${JAR_NAME:-}" ] && [ -f "$TARGET_DIR/$JAR_NAME" ]; then
    echo "$TARGET_DIR/$JAR_NAME"
    return
  fi
  jar=$(ls -t "$TARGET_DIR"/*.jar 2>/dev/null | head -n1 || true)
  if [ -z "$jar" ]; then
    return 1
  fi
  echo "$jar"
}

build() {
  echo "Building (with tests)..."
  mvn $MVN_ARGS package
}

build_fast() {
  echo "Building (skipping tests)..."
  mvn -DskipTests $MVN_ARGS package
}

run_foreground() {
  jar=$(find_jar) || {
    echo "No jar found in $TARGET_DIR, building (skipping tests)..."
    build_fast
    jar=$(find_jar) || { echo "Failed to build jar" >&2; exit 1; }
  }

  echo "Starting Dropwizard app using config: $CONFIG"
  exec java $JAVA_OPTS -jar "$jar" server "$CONFIG"
}

run_background() {
  jar=$(find_jar) || {
    echo "No jar found in $TARGET_DIR, building (skipping tests)..."
    build_fast
    jar=$(find_jar) || { echo "Failed to build jar" >&2; exit 1; }
  }

  mkdir -p "$ROOT/logs"
  logfile="$ROOT/logs/server.log"
  echo "Starting Dropwizard app in background (logs -> $logfile). Config: $CONFIG"
  nohup java $JAVA_OPTS -jar "$jar" server "$CONFIG" > "$logfile" 2>&1 &
  pid=$!
  echo $pid > "$ROOT/server.pid"
  echo "Started pid=$pid"
}

status() {
  if [ -f "$ROOT/server.pid" ]; then
    pid=$(cat "$ROOT/server.pid")
    if kill -0 "$pid" 2>/dev/null; then
      echo "Server running (pid=$pid)"
      return 0
    else
      echo "PID file exists but process $pid is not running"
      return 1
    fi
  else
    echo "No PID file found. Server is probably not running (or wasn't started with run-bg)."
    return 1
  fi
}

stop() {
  if [ -f "$ROOT/server.pid" ]; then
    pid=$(cat "$ROOT/server.pid")
    echo "Stopping pid=$pid"
    kill "$pid" && rm -f "$ROOT/server.pid"
  else
    echo "No PID file found. Nothing to stop."
  fi
}

case "${1:-help}" in
  build)
    build ;;
  build-fast|build_fast)
    build_fast ;;
  test)
    mvn test ;;
  run)
    run_foreground ;;
  run-bg|run_bg)
    run_background ;;
  status)
    status ;;
  stop)
    stop ;;
  clean)
    mvn clean ;;
  help|--help|-h)
    sed -n '1,120p' "$0" ;;
  *)
    echo "Unknown command: ${1:-}" >&2
    echo "Use: $0 help" >&2
    exit 2 ;;
esac


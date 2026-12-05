#!/usr/bin/env bash
# install.sh - Install dependencies and run tests for Turing Machine Multiplication
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "=== Installing dependencies ==="
mvn clean install -DskipTests -q

echo ""
echo "=== Running tests ==="
mvn test

echo ""
echo "=== Build complete ==="
mvn package -q
echo "JAR created: target/App.jar"
echo "Run with: java -jar target/App.jar"

#!/usr/bin/env bash
# start_mac.sh - Run the Turing Machine Multiplication application (macOS)
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Ensure JAR is built
if [ ! -f "target/App.jar" ]; then
    echo "Building project first..."
    mvn package -q
fi

echo ""
echo "Starting Turing Machine Multiplication..."
echo ""
java -jar target/App.jar

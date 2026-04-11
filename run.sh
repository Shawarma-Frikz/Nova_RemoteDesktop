#!/bin/bash
# run.sh — Run Remote Desktop App

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [ ! -d "$SCRIPT_DIR/out" ]; then
    echo "Not built yet. Building first..."
    bash "$SCRIPT_DIR/build.sh"
    if [ $? -ne 0 ]; then exit 1; fi
fi

java -cp "$SCRIPT_DIR/out" remotedesktop.Main

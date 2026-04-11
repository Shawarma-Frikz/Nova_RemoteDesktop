#!/bin/bash
# build.sh — Build Remote Desktop App

echo "======================================"
echo "  Building Remote Desktop App"
echo "======================================"

# Check for javac
if ! command -v javac &> /dev/null; then
    echo "ERROR: javac not found. Please install JDK 8 or higher."
    echo "Download from: https://adoptium.net"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -1)"

# Create output dir
mkdir -p out

# Find all Java files
find src -name "*.java" > out/sources.txt

echo "Compiling $(wc -l < out/sources.txt) source files..."
javac -d out @out/sources.txt

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Build successful!"
    echo ""
    echo "Run the app:"
    echo "  ./run.sh"
    echo "  or: java -cp out remotedesktop.Main"
else
    echo "❌ Build failed!"
    exit 1
fi

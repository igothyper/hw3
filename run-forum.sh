#!/bin/bash

# Simple Forum App Runner (No Module System)

cd "/Users/pranavkondapalli/Downloads/PranavCSE360/HW1"

echo "========================================"
echo "Starting Forum Application..."
echo "========================================"
echo ""

# Clean and compile
rm -rf bin/forumApp
mkdir -p bin
javac -cp "lib/*" -d bin src/forumApp/*.java 2>/dev/null

if [ $? -ne 0 ]; then
    echo "ERROR: Compilation failed"
    exit 1
fi

# Run the forum app
java -cp "bin:lib/*" \
     --module-path lib \
     --add-modules javafx.controls \
     forumApp.ForumAppLauncher

echo ""
echo "Application closed"

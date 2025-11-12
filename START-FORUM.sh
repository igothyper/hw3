#!/bin/bash

# Simple Forum Application Launcher
# Run this script to start the forum GUI

cd "/Users/pranavkondapalli/Downloads/PranavCSE360/HW1"

echo "=========================================="
echo "   FORUM APPLICATION LAUNCHER"
echo "=========================================="
echo ""

# Backup module-info if it exists
if [ -f "src/module-info.java" ]; then
    mv src/module-info.java src/module-info.java.bak 2>/dev/null
fi

# Clean and compile
echo "Compiling application..."
rm -rf bin/forumApp
mkdir -p bin

javac --module-path lib \
      --add-modules javafx.controls \
      -cp "lib/*" \
      -d bin \
      src/forumApp/*.java 2>&1 | grep -v "warning"

# Restore module-info
if [ -f "src/module-info.java.bak" ]; then
    mv src/module-info.java.bak src/module-info.java 2>/dev/null
fi

if [ ${PIPESTATUS[0]} -ne 0 ]; then
    echo "ERROR: Compilation failed!"
    exit 1
fi

echo "✓ Compiled successfully"
echo ""
echo "Starting Forum Application..."
echo "=========================================="
echo ""

# Run the application
java --module-path lib \
     --add-modules javafx.controls \
     -cp "bin:lib/*" \
     forumApp.ForumAppLauncher

echo ""
echo "=========================================="
echo "Forum application closed"
echo "=========================================="

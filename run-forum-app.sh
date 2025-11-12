#!/bin/bash

# Forum App GUI Runner
# This script compiles and runs the forum application with JavaFX

PROJECT_DIR="/Users/pranavkondapalli/Downloads/PranavCSE360/HW1"
cd "$PROJECT_DIR"

echo "========================================"
echo "Forum Application Launcher"
echo "========================================"
echo ""

# Set up JavaFX module path
JAVAFX_LIB="$PROJECT_DIR/lib"

echo "Compiling forum application..."

# Compile all source files with JavaFX
javac --module-path "$JAVAFX_LIB" \
      --add-modules javafx.controls,javafx.fxml \
      -d bin \
      src/module-info.java \
      src/forumApp/*.java 2>&1 | grep -v "warning" | head -20

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    echo "Make sure JavaFX libraries are in the lib/ folder"
    exit 1
fi

echo "✓ Compilation successful!"
echo ""
echo "Starting Forum Application..."
echo "========================================"
echo ""

# Run the forum application with proper JavaFX options
java --module-path "$JAVAFX_LIB" \
     --add-modules javafx.controls,javafx.fxml \
     --add-opens javafx.graphics/com.sun.javafx.application=ALL-UNNAMED \
     -Djavafx.platform=desktop \
     -cp bin \
     forumApp.ForumAppLauncher

echo ""
echo "========================================"
echo "Application closed"
echo "========================================"

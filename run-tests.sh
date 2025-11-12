#!/bin/bash

# Forum App JUnit Test Runner
# This script compiles and runs the ForumAppTest suite

PROJECT_DIR="/Users/pranavkondapalli/Downloads/PranavCSE360/HW1"
cd "$PROJECT_DIR"

echo "========================================"
echo "Forum App JUnit Test Runner"
echo "========================================"
echo ""

# Clean build directory
echo "Cleaning build directory..."
rm -rf bin/forumApp bin/forum bin/FoundationsF25
find bin -name "module-info.class" -delete 2>/dev/null
mkdir -p bin

# Temporarily move module-info.java to avoid module issues
if [ -f "src/module-info.java" ]; then
    mv src/module-info.java src/module-info.java.tmp
fi

# Compile source files (without GUI)
echo "Compiling source files..."
javac -d bin \
    src/forumApp/Post.java \
    src/forumApp/Reply.java \
    src/forumApp/Thread.java \
    src/forumApp/PostCollection.java \
    src/forumApp/ReplyCollection.java

COMPILE_STATUS=$?

# Restore module-info.java
if [ -f "src/module-info.java.tmp" ]; then
    mv src/module-info.java.tmp src/module-info.java
fi

if [ $COMPILE_STATUS -ne 0 ]; then
    echo "ERROR: Source compilation failed!"
    exit 1
fi

# Compile test files (suppress warnings)
echo "Compiling test files..."
javac -cp "lib/junit-jupiter-api-5.10.0.jar:bin" -d bin \
    test/forum/ForumAppTest.java 2>&1 | grep -v "warning: unknown enum" | grep -v "reason:" | head -5

if [ ${PIPESTATUS[0]} -ne 0 ]; then
    echo "ERROR: Test compilation failed!"
    exit 1
fi

# Run tests
echo ""
echo "Running tests..."
echo "========================================"
java -jar lib/junit-platform-console-standalone-1.10.0.jar \
    --class-path bin \
    --scan-class-path 2>&1 | grep -v "WARNING: Delegated"

echo ""
echo "========================================"
echo "Test execution complete!"
echo "========================================"

#!/bin/bash
echo "Running ForumAppTest..."
cd "/Users/pranavkondapalli/Downloads/PranavCSE360/HW1"

# Move module-info temporarily
if [ -f "src/module-info.java" ]; then
    mv src/module-info.java src/module-info.java.tmp
fi

# Compile
javac -d bin src/forumApp/*.java 2>/dev/null
javac -cp "lib/junit-jupiter-api-5.10.0.jar:bin" -d bin test/forum/ForumAppTest.java 2>/dev/null

# Restore module-info
if [ -f "src/module-info.java.tmp" ]; then
    mv src/module-info.java.tmp src/module-info.java
fi

# Run tests
java -jar lib/junit-platform-console-standalone-1.10.0.jar --class-path bin --scan-class-path

# JUnit Testing Instructions for Forum Application

## Test File Location
- **Test File**: `test/forum/ForumAppTest.java`
- **Tests Implemented**: 11 comprehensive JUnit tests

## What's Been Tested

### The 8 Requested Tests:

1. **testPostConstructorValidation** - Tests Post constructor with null/empty messages
2. **testPostReadStatus** - Tests post read/unread status tracking
3. **testPostReplyManagement** - Tests adding and removing replies from posts
4. **testPostContentUpdate** - Tests updating post content with validation
5. **testThreadPostManagement** - Tests adding and removing posts from threads
6. **testPostCollectionFiltering** - Tests filtering posts by author and keywords
7. **testReplyContentUpdateAndValidation** - Tests reply content updates
8. **testPostDeleteFunctionality** - Tests soft-delete functionality

### 3 Bonus Tests:

9. **testThreadConstructorValidation** - Tests Thread constructor validation
10. **testReplyConstructorValidation** - Tests Reply constructor validation
11. **testReplyReadStatus** - Tests reply read/unread status

---

## How to Run the Tests

### Option 1: Run Using the Script (Easiest - Command Line)

Simply run this command from the project root:

```bash
./run-tests.sh
```

This script will:
- Clean the build directory
- Compile the source files
- Compile the test files
- Run all tests
- Display results

**Expected Output:**
```
========================================
Forum App JUnit Test Runner
========================================

Cleaning build directory...
Compiling source files...
Compiling test files...

Running tests...
========================================

✔ All 11 tests passed!
```

---

### Option 2: Run in Eclipse (Recommended for Development)

1. **Open the project in Eclipse**
   - File → Open Projects from File System
   - Navigate to the HW1 folder

2. **Add JUnit 5 to your build path** (if not already added):
   - Right-click on the project → Build Path → Add Libraries
   - Select "JUnit" → Next
   - Choose "JUnit 5" (JUnit Jupiter) → Finish

3. **Run all tests**:
   - Navigate to `test/forum/ForumAppTest.java` in Package Explorer
   - Right-click on the file → Run As → JUnit Test
   - The JUnit view will open showing all test results

4. **Run a single test**:
   - Expand the test file in Package Explorer
   - Right-click on a specific test method
   - Run As → JUnit Test

**Benefits of Eclipse:**
- Visual test results with green/red indicators
- Click on failed tests to jump to the code
- Debug tests with breakpoints
- No command-line setup needed

---

### Option 3: Manual Command Line Execution

If you want to run tests manually:

```bash
# Navigate to project directory
cd /Users/pranavkondapalli/Downloads/PranavCSE360/HW1

# Clean bin directory
rm -rf bin/forumApp bin/forum
mkdir -p bin

# Compile source files (temporarily move module-info.java)
mv src/module-info.java src/module-info.java.tmp
javac -d bin src/forumApp/Post.java src/forumApp/Reply.java \
    src/forumApp/Thread.java src/forumApp/PostCollection.java \
    src/forumApp/ReplyCollection.java
mv src/module-info.java.tmp src/module-info.java

# Compile test file
javac -cp "lib/junit-jupiter-api-5.10.0.jar:bin" -d bin \
    test/forum/ForumAppTest.java

# Run tests
java -jar lib/junit-platform-console-standalone-1.10.0.jar \
    --class-path bin --scan-class-path
```

---

## Test Coverage Summary

| Class | Methods Tested | Coverage |
|-------|----------------|----------|
| **Post** | Constructor, getters, markAsRead(), updateContent(), addReply(), removeReply(), deletePost() | ✓ Complete |
| **Reply** | Constructor, getters, markAsRead(), updateContent() | ✓ Complete |
| **Thread** | Constructor, getters, addPost(), removePost() | ✓ Complete |
| **PostCollection** | addPost(), removePost(), getAllPosts(), getPosts(filter) | ✓ Complete |
| **ReplyCollection** | Not directly tested (covered by Post tests) | Partial |

---

## What the Tests Verify

### Validation Tests
- ✓ Null input handling
- ✓ Empty string handling
- ✓ Whitespace-only input handling
- ✓ Proper exception throwing

### Functionality Tests
- ✓ Read/unread status tracking
- ✓ Content updates
- ✓ Collection management (add/remove)
- ✓ Filtering with predicates
- ✓ Soft delete functionality

### Data Integrity Tests
- ✓ Proper ID assignment
- ✓ Author preservation
- ✓ Reply count accuracy
- ✓ Filter precision

---

## Downloaded Dependencies

The following JUnit libraries have been downloaded to the `lib/` folder:

1. **junit-jupiter-api-5.10.0.jar** - JUnit 5 API for writing tests
2. **junit-jupiter-engine-5.10.0.jar** - JUnit 5 test engine
3. **junit-platform-console-standalone-1.10.0.jar** - Console runner

---

## Bug Fixes Made

While implementing the tests, one bug was discovered and fixed:

**Issue**: In `Post.java` constructor, the null check came AFTER calling `.trim()`, causing a `NullPointerException`.

**Fixed Code** (line 33):
```java
if(message == null || message.trim().isEmpty())  // Fixed order
```

---

## Test Results

**Status**: ✅ All 11 tests passing

```
Test run finished after 57 ms
[        11 tests found           ]
[         0 tests skipped         ]
[        11 tests started         ]
[         0 tests aborted         ]
[        11 tests successful      ]  ✓
[         0 tests failed          ]  ✓
```

---

## Additional Notes

- The warnings during compilation about "Status.STABLE" are harmless and can be ignored
- The test script automatically handles module-info.java conflicts
- Tests are independent and can run in any order
- All tests use descriptive assertion messages for easy debugging

---

## Questions or Issues?

If tests fail:
1. Make sure you're in the correct directory
2. Verify JUnit jars are in the `lib/` folder
3. Check that source files haven't been modified
4. Try running `./run-tests.sh` again with a clean build

Happy Testing! 🧪

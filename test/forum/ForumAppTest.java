package forum;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import forumApp.Post;
import forumApp.Reply;
import forumApp.Thread;
import forumApp.PostCollection;
import forumApp.ReplyCollection;

/*
 * Comprehensive JUnit test suite for the forumApp package.
 * Tests Post, Reply, Thread, PostCollection, and ReplyCollection classes.
 */
class ForumAppTest {

    /*
     * Test 1: Post Constructor Validation.
     *
     *
     */
    @Test
    void testPostConstructorValidation() {
        // Test with null message
        assertThrows(IllegalArgumentException.class, () -> {
            new Post(1, "John", null);
        }, "Creating a post with null message should throw IllegalArgumentException");

        // Test with empty message
        assertThrows(IllegalArgumentException.class, () -> {
            new Post(2, "Jane", "");
        }, "Creating a post with empty message should throw IllegalArgumentException");

        // Test with whitespace-only message
        assertThrows(IllegalArgumentException.class, () -> {
            new Post(3, "Bob", "   ");
        }, "Creating a post with whitespace-only message should throw IllegalArgumentException");

        // Test with valid message (should not throw)
        assertDoesNotThrow(() -> {
            new Post(4, "Alice", "Valid message");
        }, "Creating a post with valid message should succeed");
    }

    /*
     * Test 2: Post Read Status.
     *
     */
    @Test
    void testPostReadStatus() {
        // Create a new post
        Post post = new Post(1, "TestAuthor", "Test message");

        // Verify initial read status is false
        assertFalse(post.hasBeenRead(), "New post should be unread");

        // Mark the post as read
        post.markAsRead();

        // Verify read status is now true
        assertTrue(post.hasBeenRead(), "Post should be marked as read after calling markAsRead()");
    }

    /*
     * Test 3: Post Reply Management.
     *
     *
     */
    @Test
    void testPostReplyManagement() {
        // Create a post
        Post post = new Post(1, "Author1", "Original post content");

        // Verify no replies initially
        assertEquals(0, post.getReplies().size(), "New post should have zero replies");

        // Add first reply
        Reply reply1 = new Reply(1, "Commenter1", "First reply");
        post.addReply(reply1);
        assertEquals(1, post.getReplies().size(), "Post should have 1 reply after adding first reply");

        // Add second reply
        Reply reply2 = new Reply(2, "Commenter2", "Second reply");
        post.addReply(reply2);
        assertEquals(2, post.getReplies().size(), "Post should have 2 replies after adding second reply");

        // Add third reply
        Reply reply3 = new Reply(3, "Commenter3", "Third reply");
        post.addReply(reply3);
        assertEquals(3, post.getReplies().size(), "Post should have 3 replies after adding third reply");

        // Remove a reply
        post.removeReply(reply2);
        assertEquals(2, post.getReplies().size(), "Post should have 2 replies after removing one");

        // Verify the correct reply was removed
        assertTrue(post.getReplies().contains(reply1), "Reply1 should still be present");
        assertFalse(post.getReplies().contains(reply2), "Reply2 should be removed");
        assertTrue(post.getReplies().contains(reply3), "Reply3 should still be present");
    }

    /*
     * Test 4: Post Content Update.
     *
     *
     */
    @Test
    void testPostContentUpdate() {
        // Create a post with initial content
        Post post = new Post(1, "Author", "Initial content");
        assertEquals("Initial content", post.getMessage(), "Initial message should match");

        // Update content with valid text
        post.updateContent("Updated content");
        assertEquals("Updated content", post.getMessage(), "Message should be updated");

        // Test updating with null content
        assertThrows(IllegalArgumentException.class, () -> {
            post.updateContent(null);
        }, "Updating post with null content should throw IllegalArgumentException");

        // Test updating with empty string
        assertThrows(IllegalArgumentException.class, () -> {
            post.updateContent("");
        }, "Updating post with empty content should throw IllegalArgumentException");

        // Test updating with whitespace-only string
        assertThrows(IllegalArgumentException.class, () -> {
            post.updateContent("   ");
        }, "Updating post with whitespace-only content should throw IllegalArgumentException");

        // Verify content wasn't changed by invalid updates
        assertEquals("Updated content", post.getMessage(),
            "Message should remain unchanged after invalid update attempts");
    }

    /*
     * Test 5: Thread Post Management.
     *
     *
     */
    @Test
    void testThreadPostManagement() {
        // Create a thread
        Thread thread = new Thread(1, "General Discussion");

        // Verify no posts initially
        assertEquals(0, thread.getPosts().size(), "New thread should have zero posts");

        // Add first post
        Post post1 = new Post(1, "User1", "First post");
        thread.addPost(post1);
        assertEquals(1, thread.getPosts().size(), "Thread should have 1 post");

        // Add second post
        Post post2 = new Post(2, "User2", "Second post");
        thread.addPost(post2);
        assertEquals(2, thread.getPosts().size(), "Thread should have 2 posts");

        // Add third post
        Post post3 = new Post(3, "User3", "Third post");
        thread.addPost(post3);
        assertEquals(3, thread.getPosts().size(), "Thread should have 3 posts");

        // Remove a post
        thread.removePost(post2);
        assertEquals(2, thread.getPosts().size(), "Thread should have 2 posts after removing one");

        // Verify the correct post was removed
        assertTrue(thread.getPosts().contains(post1), "Post1 should still be present");
        assertFalse(thread.getPosts().contains(post2), "Post2 should be removed");
        assertTrue(thread.getPosts().contains(post3), "Post3 should still be present");
    }

    /*
     * Test 6: PostCollection Filtering.
     *
     *
     */
    @Test
    void testPostCollectionFiltering() {
        // Create a PostCollection
        PostCollection collection = new PostCollection();

        // Add posts by different authors
        Post post1 = new Post(1, "Alice", "Alice's first post");
        Post post2 = new Post(2, "Bob", "Bob's post");
        Post post3 = new Post(3, "Alice", "Alice's second post");
        Post post4 = new Post(4, "Charlie", "Charlie's post");
        Post post5 = new Post(5, "Alice", "Alice's third post");

        collection.addPost(post1);
        collection.addPost(post2);
        collection.addPost(post3);
        collection.addPost(post4);
        collection.addPost(post5);

        // Verify all posts are in collection
        assertEquals(5, collection.getAllPosts().size(), "Collection should have 5 posts");

        // Filter posts by author "Alice"
        var alicePosts = collection.getPosts(post -> "Alice".equals(post.getAuthor()));
        assertEquals(3, alicePosts.size(), "Should find 3 posts by Alice");

        // Verify all filtered posts are by Alice
        for (Post post : alicePosts) {
            assertEquals("Alice", post.getAuthor(), "Filtered post should be by Alice");
        }

        // Filter posts by author "Bob"
        var bobPosts = collection.getPosts(post -> "Bob".equals(post.getAuthor()));
        assertEquals(1, bobPosts.size(), "Should find 1 post by Bob");
        assertEquals(post2, bobPosts.get(0), "Should find Bob's specific post");

        // Filter posts containing specific keyword in message
        var keywordPosts = collection.getPosts(post -> post.getMessage().contains("first"));
        assertEquals(1, keywordPosts.size(), "Should find 1 post containing 'first'");
        assertEquals(post1, keywordPosts.get(0), "Should find the correct post with keyword");
    }

    /*
     * Test 7: Reply Content Update and Validation.
     *
     *
     */
    @Test
    void testReplyContentUpdateAndValidation() {
        // Create a reply with initial content
        Reply reply = new Reply(1, "Commenter", "Initial reply content");
        assertEquals("Initial reply content", reply.getContent(), "Initial content should match");

        // Update content with valid text
        reply.updateContent("Updated reply content");
        assertEquals("Updated reply content", reply.getContent(), "Content should be updated");

        // Test updating with null content
        assertThrows(IllegalArgumentException.class, () -> {
            reply.updateContent(null);
        }, "Updating reply with null content should throw IllegalArgumentException");

        // Test updating with empty string
        assertThrows(IllegalArgumentException.class, () -> {
            reply.updateContent("");
        }, "Updating reply with empty content should throw IllegalArgumentException");

        // Test updating with whitespace-only string
        assertThrows(IllegalArgumentException.class, () -> {
            reply.updateContent("   ");
        }, "Updating reply with whitespace-only content should throw IllegalArgumentException");

        // Verify content wasn't changed by invalid updates
        assertEquals("Updated reply content", reply.getContent(),
            "Content should remain unchanged after invalid update attempts");
    }

    /*
     * Test 8: Post Delete Functionality.
     *
     *
     */
    @Test
    void testPostDeleteFunctionality() {
        // Create a post with specific message content
        Post post = new Post(1, "Author", "This is my important message");
        assertEquals("This is my important message", post.getMessage(), "Initial message should match");

        // Call deletePost()
        post.deletePost();

        // Verify message is replaced with deletion notice
        assertEquals("[Deleted by user]", post.getMessage(),
            "Message should be replaced with '[Deleted by user]' after deletion");

        // Verify other properties remain intact
        assertEquals(1, post.getId(), "Post ID should remain unchanged");
        assertEquals("Author", post.getAuthor(), "Author should remain unchanged");
    }

    /*
     * Test 9 : Thread Constructor Validation.
     *
     *
     */
    @Test
    void testThreadConstructorValidation() {
        // Test with null name
        assertThrows(IllegalArgumentException.class, () -> {
            new Thread(1, null);
        }, "Creating a thread with null name should throw IllegalArgumentException");

        // Test with empty name
        assertThrows(IllegalArgumentException.class, () -> {
            new Thread(2, "");
        }, "Creating a thread with empty name should throw IllegalArgumentException");

        // Test with whitespace-only name
        assertThrows(IllegalArgumentException.class, () -> {
            new Thread(3, "   ");
        }, "Creating a thread with whitespace-only name should throw IllegalArgumentException");

        // Test with valid name (should not throw)
        assertDoesNotThrow(() -> {
            new Thread(4, "Valid Thread Name");
        }, "Creating a thread with valid name should succeed");
    }

    /*
     * Test 10: Reply Constructor Validation.
     *
     *
     */
    @Test
    void testReplyConstructorValidation() {
        // Test with null message
        assertThrows(IllegalArgumentException.class, () -> {
            new Reply(1, "Author", null);
        }, "Creating a reply with null message should throw IllegalArgumentException");

        // Test with empty message
        assertThrows(IllegalArgumentException.class, () -> {
            new Reply(2, "Author", "");
        }, "Creating a reply with empty message should throw IllegalArgumentException");

        // Test with whitespace-only message
        assertThrows(IllegalArgumentException.class, () -> {
            new Reply(3, "Author", "   ");
        }, "Creating a reply with whitespace-only message should throw IllegalArgumentException");

        // Test with valid message (should not throw)
        assertDoesNotThrow(() -> {
            new Reply(4, "Author", "Valid reply message");
        }, "Creating a reply with valid message should succeed");
    }

    /*
     * Test 11: Reply Read Status.
     *
     *
     */
    @Test
    void testReplyReadStatus() {
        // Create a new reply
        Reply reply = new Reply(1, "Commenter", "Test reply");

        // Verify initial read status is false
        assertFalse(reply.isRead(), "New reply should be unread");

        // Mark the reply as read
        reply.markAsRead();

        // Verify read status is now true
        assertTrue(reply.isRead(), "Reply should be marked as read after calling markAsRead()");
    }
}

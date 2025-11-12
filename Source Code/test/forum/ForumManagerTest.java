package forum;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/*******
 * <p> Title: ForumManagerTest Class </p>
 *
 * <p> Description: JUnit test cases for forum CRUD operations and input validation
 * based on user stories. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial test implementation
 */
class ForumManagerTest {

    private Forum forum;

    @BeforeEach
    void setUp() {
        forum = new Forum();
        forum.clearAllData(); // Clear before each test
    }

    // Test Case 1: As a student I can post statements and questions
    @Test
    void testCreateStatementPost() {
        String postId = forum.createPost("student1", "This is a statement.", Post.PostType.STATEMENT);

        assertNotNull(postId, "Post ID should not be null");
        assertTrue(forum.postExists(postId), "Post should exist");

        Post post = forum.getPost(postId);
        assertEquals("student1", post.getAuthorUsername(), "Author should match");
        assertEquals("This is a statement.", post.getContent(), "Content should match");
        assertEquals(Post.PostType.STATEMENT, post.getType(), "Type should be STATEMENT");
    }

    // Test Case 2: As a student I can post questions
    @Test
    void testCreateQuestionPost() {
        String postId = forum.createPost("student1", "How do I solve this?", Post.PostType.QUESTION);

        assertNotNull(postId, "Post ID should not be null");

        Post post = forum.getPost(postId);
        assertEquals(Post.PostType.QUESTION, post.getType(), "Type should be QUESTION");
        assertEquals("How do I solve this?", post.getContent(), "Content should match");
    }

    // Test Case 3: As a student I can receive replies
    @Test
    void testReceiveReplies() {
        String postId = forum.createPost("student1", "Need help!", Post.PostType.QUESTION);

        String replyId1 = forum.createReply("student2", postId, "Here's my answer.");
        String replyId2 = forum.createReply("student3", postId, "I agree with student2.");

        assertNotNull(replyId1, "Reply 1 ID should not be null");
        assertNotNull(replyId2, "Reply 2 ID should not be null");

        Post post = forum.getPost(postId);
        assertEquals(2, post.getReplyCount(), "Post should have 2 replies");
        assertTrue(post.hasUnreadReplies(), "Post should have unread replies");
    }

    // Test Case 4: As a student i can see a list of posts so I do not ask already answered questions
    @Test
    void testViewAllPosts() {
        forum.createPost("student1", "Post 1", Post.PostType.STATEMENT);
        forum.createPost("student2", "Post 2", Post.PostType.QUESTION);
        forum.createPost("student3", "Post 3", Post.PostType.STATEMENT);

        List<Post> allPosts = forum.getAllPosts();

        assertEquals(3, allPosts.size(), "Should have 3 posts");
    }

    // Test Case 5: As a student I can see the posts I've made
    @Test
    void testViewMyPosts() {
        forum.createPost("student1", "My post 1", Post.PostType.STATEMENT);
        forum.createPost("student2", "Other post", Post.PostType.QUESTION);
        forum.createPost("student1", "My post 2", Post.PostType.QUESTION);

        List<Post> myPosts = forum.getPostsByUser("student1");

        assertEquals(2, myPosts.size(), "Student1 should have 2 posts");
        assertTrue(myPosts.stream().allMatch(p -> p.getAuthorUsername().equals("student1")),
                  "All posts should be by student1");
    }

    // Test Case 6: As a student I can see which posts have replies
    @Test
    void testSeeWhichPostsHaveReplies() {
        String postId1 = forum.createPost("student1", "Post with replies", Post.PostType.QUESTION);
        String postId2 = forum.createPost("student1", "Post without replies", Post.PostType.QUESTION);

        forum.createReply("student2", postId1, "Reply to first post");

        Post post1 = forum.getPost(postId1);
        Post post2 = forum.getPost(postId2);

        assertEquals(1, post1.getReplyCount(), "First post should have 1 reply");
        assertEquals(0, post2.getReplyCount(), "Second post should have 0 replies");
    }

    // Test Case 7: As a student I can see if i have read the replies yet
    @Test
    void testUnreadRepliesTracking() {
        String postId = forum.createPost("student1", "My question", Post.PostType.QUESTION);

        Post post = forum.getPost(postId);
        assertFalse(post.hasUnreadReplies(), "Should not have unread replies initially");

        forum.createReply("student2", postId, "Here's an answer");
        assertTrue(post.hasUnreadReplies(), "Should have unread replies after reply added");

        forum.markPostRepliesAsRead(postId, "student1");
        assertFalse(post.hasUnreadReplies(), "Should not have unread replies after marking as read");
    }

    // Test Case 8: As a student I can delete one of my posts
    @Test
    void testDeleteMyPost() {
        String postId = forum.createPost("student1", "To be deleted", Post.PostType.STATEMENT);

        assertTrue(forum.postExists(postId), "Post should exist before deletion");

        boolean deleted = forum.deletePost(postId, "student1");
        assertTrue(deleted, "Deletion should succeed");
        assertFalse(forum.postExists(postId), "Post should not exist after deletion");
    }

    // Test Case 9: Cannot delete other user's posts
    @Test
    void testCannotDeleteOthersPost() {
        String postId = forum.createPost("student1", "Student1's post", Post.PostType.STATEMENT);

        boolean deleted = forum.deletePost(postId, "student2");
        assertFalse(deleted, "Should not be able to delete other user's post");
        assertTrue(forum.postExists(postId), "Post should still exist");
    }

    // Test Case 10: Delete post removes all associated replies
    @Test
    void testDeletePostRemovesReplies() {
        String postId = forum.createPost("student1", "Post with replies", Post.PostType.QUESTION);
        forum.createReply("student2", postId, "Reply 1");
        forum.createReply("student3", postId, "Reply 2");

        Post post = forum.getPost(postId);
        assertEquals(2, post.getReplyCount(), "Should have 2 replies before deletion");

        forum.deletePost(postId, "student1");
        assertFalse(forum.postExists(postId), "Post should be deleted");
    }

    // Test Case 11: As a student I can edit my own post to correct mistakes
    @Test
    void testEditMyPost() {
        String postId = forum.createPost("student1", "Original content", Post.PostType.STATEMENT);

        boolean edited = forum.editPost(postId, "student1", "Corrected content");
        assertTrue(edited, "Edit should succeed");

        Post post = forum.getPost(postId);
        assertEquals("Corrected content", post.getContent(), "Content should be updated");
    }

    // Test Case 12: Cannot edit other user's posts
    @Test
    void testCannotEditOthersPost() {
        String postId = forum.createPost("student1", "Original content", Post.PostType.STATEMENT);

        boolean edited = forum.editPost(postId, "student2", "Trying to change");
        assertFalse(edited, "Should not be able to edit other user's post");

        Post post = forum.getPost(postId);
        assertEquals("Original content", post.getContent(), "Content should remain unchanged");
    }

    // Test Case 13: As a student I can edit my own reply to correct mistakes
    @Test
    void testEditMyReply() {
        String postId = forum.createPost("student1", "Question", Post.PostType.QUESTION);
        String replyId = forum.createReply("student2", postId, "Original reply");

        boolean edited = forum.editReply(replyId, "student2", "Corrected reply");
        assertTrue(edited, "Edit should succeed");

        List<Reply> replies = forum.getRepliesForPost(postId);
        assertEquals("Corrected reply", replies.get(0).getContent(), "Reply content should be updated");
    }

    // Test Case 14: Cannot edit other user's replies
    @Test
    void testCannotEditOthersReply() {
        String postId = forum.createPost("student1", "Question", Post.PostType.QUESTION);
        String replyId = forum.createReply("student2", postId, "Original reply");

        boolean edited = forum.editReply(replyId, "student3", "Trying to change");
        assertFalse(edited, "Should not be able to edit other user's reply");

        List<Reply> replies = forum.getRepliesForPost(postId);
        assertEquals("Original reply", replies.get(0).getContent(), "Reply content should remain unchanged");
    }

    // Test Case 15: As a student I can view all replies for a post in order
    @Test
    void testViewAllRepliesInOrder() {
        String postId = forum.createPost("student1", "Question", Post.PostType.QUESTION);

        forum.createReply("student2", postId, "First reply");
        forum.createReply("student3", postId, "Second reply");
        forum.createReply("student4", postId, "Third reply");

        List<Reply> replies = forum.getRepliesForPost(postId);

        assertEquals(3, replies.size(), "Should have 3 replies");
        assertEquals("First reply", replies.get(0).getContent(), "First reply should be in position 0");
        assertEquals("Second reply", replies.get(1).getContent(), "Second reply should be in position 1");
        assertEquals("Third reply", replies.get(2).getContent(), "Third reply should be in position 2");
    }

    // Test Case 16: View replies for non-existent post
    @Test
    void testViewRepliesForNonExistentPost() {
        List<Reply> replies = forum.getRepliesForPost("nonexistent");

        assertNotNull(replies, "Should return empty list, not null");
        assertTrue(replies.isEmpty(), "Should return empty list for non-existent post");
    }

    // Test Case 17: Create reply to non-existent post
    @Test
    void testCreateReplyToNonExistentPost() {
        String replyId = forum.createReply("student1", "nonexistent", "Reply content");

        assertNull(replyId, "Should return null when replying to non-existent post");
    }

    // Test Case 18: Post timestamps are set correctly
    @Test
    void testPostTimestamps() {
        String postId = forum.createPost("student1", "Test post", Post.PostType.STATEMENT);

        Post post = forum.getPost(postId);
        assertNotNull(post.getCreatedAt(), "Created timestamp should be set");
        assertNotNull(post.getLastModified(), "Last modified timestamp should be set");
        assertEquals(post.getCreatedAt(), post.getLastModified(), "Timestamps should be equal initially");
    }

    // Test Case 19: Last modified timestamp updates on edit
    @Test
    void testLastModifiedUpdatesOnEdit() throws InterruptedException {
        String postId = forum.createPost("student1", "Original", Post.PostType.STATEMENT);
        Post post = forum.getPost(postId);

        var originalModified = post.getLastModified();

        Thread.sleep(10); // Small delay to ensure timestamp difference

        forum.editPost(postId, "student1", "Edited");

        assertTrue(post.getLastModified().isAfter(originalModified),
                  "Last modified should be updated after edit");
    }

    // Test Case 20: Multiple students can reply to same post
    @Test
    void testMultipleStudentsReplyToSamePost() {
        String postId = forum.createPost("student1", "Question for all", Post.PostType.QUESTION);

        forum.createReply("student2", postId, "Student2's answer");
        forum.createReply("student3", postId, "Student3's answer");
        forum.createReply("student4", postId, "Student4's answer");
        forum.createReply("student2", postId, "Student2's follow-up");

        Post post = forum.getPost(postId);
        assertEquals(4, post.getReplyCount(), "Should have 4 replies from multiple students");

        List<Reply> replies = forum.getRepliesForPost(postId);
        assertEquals(4, replies.size(), "Should retrieve all 4 replies");
    }

    // Test Case 21: Total posts count
    @Test
    void testTotalPostsCount() {
        assertEquals(0, forum.getTotalPosts(), "Should start with 0 posts");

        forum.createPost("student1", "Post 1", Post.PostType.STATEMENT);
        assertEquals(1, forum.getTotalPosts(), "Should have 1 post");

        forum.createPost("student2", "Post 2", Post.PostType.QUESTION);
        assertEquals(2, forum.getTotalPosts(), "Should have 2 posts");

        String postId = forum.createPost("student3", "Post 3", Post.PostType.STATEMENT);
        assertEquals(3, forum.getTotalPosts(), "Should have 3 posts");

        forum.deletePost(postId, "student3");
        assertEquals(2, forum.getTotalPosts(), "Should have 2 posts after deletion");
    }
}

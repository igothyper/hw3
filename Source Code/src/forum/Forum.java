package forum;

import java.util.List;
import java.util.UUID;

/*******
 * <p> Title: Forum Class </p>
 *
 * <p> Description: Main forum manager that coordinates posts and replies collections,
 * implementing all CRUD operations for the student discussion forum user stories. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Refactored with collection-based structure
 */
public class Forum {
    private Posts_Collection postsCollection;
    private Reply_Collection replyCollection;

    public Forum() {
        this.postsCollection = new Posts_Collection();
        this.replyCollection = new Reply_Collection();
    }

    /**
     * User Story: As a student I can post statements and questions and receive replies
     * so i can benefit from the insights and ideas of others
     */
    public String createPost(String username, String content, Post.PostType type) {
        String postId = UUID.randomUUID().toString().substring(0, 8);
        Post post = new Post(postId, username, content, type);
        postsCollection.addPost(post);
        return postId;
    }

    /**
     * User Story: As a student I can post statements and questions and receive replies
     */
    public String createReply(String username, String postId, String content) {
        Post post = postsCollection.getPost(postId);
        if (post == null) {
            return null;
        }

        String replyId = UUID.randomUUID().toString().substring(0, 8);
        Reply reply = new Reply(replyId, postId, username, content);

        replyCollection.addReply(reply);
        post.addReply(reply);
        postsCollection.updatePost(); // Save post with updated reply reference

        return replyId;
    }

    /**
     * User Story: As a student i can see a list of posts so I do not ask already answered questions
     */
    public List<Post> getAllPosts() {
        return postsCollection.getAllPosts();
    }

    /**
     * User Story: As a student I can see the posts I've made and which ones have replies
     * and if i have read the replies yet
     */
    public List<Post> getPostsByUser(String username) {
        return postsCollection.getPostsByUser(username);
    }

    /**
     * User Story: As a student I can delete one of my posts, with an are you sure confirmation.
     */
    public boolean deletePost(String postId, String username) {
        Post post = postsCollection.getPost(postId);
        if (post == null) {
            return false;
        }

        // Only allow author to delete their own post
        if (!post.getAuthorUsername().equals(username)) {
            return false;
        }

        // Remove all replies associated with this post
        replyCollection.removeRepliesForPost(postId);

        // Remove the post
        return postsCollection.removePost(postId);
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    public boolean editPost(String postId, String username, String newContent) {
        Post post = postsCollection.getPost(postId);
        if (post == null) {
            return false;
        }

        // Only allow author to edit their own post
        if (!post.getAuthorUsername().equals(username)) {
            return false;
        }

        post.editContent(newContent);
        postsCollection.updatePost();
        return true;
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    public boolean editReply(String replyId, String username, String newContent) {
        Reply reply = replyCollection.getReply(replyId);
        if (reply == null) {
            return false;
        }

        // Only allow author to edit their own reply
        if (!reply.getAuthorUsername().equals(username)) {
            return false;
        }

        reply.editContent(newContent);
        replyCollection.updateReply();
        return true;
    }

    /**
     * User Story: As a student I can view all replies for a post so I can read the
     * conversation thread in order
     */
    public List<Reply> getRepliesForPost(String postId) {
        Post post = postsCollection.getPost(postId);
        if (post == null) {
            return replyCollection.getRepliesForPost(postId);
        }
        return post.getReplies();
    }

    /**
     * Mark replies as read for a specific post
     */
    public void markPostRepliesAsRead(String postId, String username) {
        Post post = postsCollection.getPost(postId);
        if (post != null && post.getAuthorUsername().equals(username)) {
            post.markRepliesAsRead();
            postsCollection.updatePost();
        }
    }

    /**
     * Get a specific post by ID
     */
    public Post getPost(String postId) {
        return postsCollection.getPost(postId);
    }

    /**
     * Check if a post exists
     */
    public boolean postExists(String postId) {
        return postsCollection.postExists(postId);
    }

    /**
     * Get total number of posts
     */
    public int getTotalPosts() {
        return postsCollection.getTotalPosts();
    }

    /**
     * Clear all forum data (for testing)
     */
    public void clearAllData() {
        postsCollection.clearAll();
        replyCollection.clearAll();
    }
}

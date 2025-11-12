package forum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/*******
 * <p> Title: ForumManager Class </p>
 *
 * <p> Description: Manages forum posts and replies, implementing CRUD operations
 * for student discussion forum user stories. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation for CRUD user stories
 */
public class ForumManager {
    private Map<String, Post> posts;
    private Map<String, Reply> replies;
    private ForumStorage storage;

    public ForumManager() {
        this.storage = new ForumStorage();
        this.posts = storage.loadPosts();
        this.replies = storage.loadReplies();
    }

    /**
     * User Story: As a student I can post statements and questions and receive replies
     * so i can benefit from the insights and ideas of others
     */
    public String createPost(String username, String content, Post.PostType type) {
        String postId = UUID.randomUUID().toString().substring(0, 8);
        Post post = new Post(postId, username, content, type);
        posts.put(postId, post);
        saveData();
        return postId;
    }

    /**
     * User Story: As a student I can post statements and questions and receive replies
     */
    public String createReply(String username, String postId, String content) {
        Post post = posts.get(postId);
        if (post == null) {
            return null;
        }

        String replyId = UUID.randomUUID().toString().substring(0, 8);
        Reply reply = new Reply(replyId, postId, username, content);
        replies.put(replyId, reply);
        post.addReply(reply);
        saveData();

        return replyId;
    }

    /**
     * User Story: As a student i can see a list of posts so I do not ask already answered questions
     */
    public List<Post> getAllPosts() {
        return new ArrayList<>(posts.values());
    }

    /**
     * User Story: As a student I can see the posts I've made and which ones have replies
     * and if i have read the replies yet
     */
    public List<Post> getPostsByUser(String username) {
        return posts.values().stream()
                   .filter(post -> post.getAuthorUsername().equals(username))
                   .collect(Collectors.toList());
    }

    /**
     * User Story: As a student I can delete one of my posts, with an are you sure confirmation.
     */
    public boolean deletePost(String postId, String username) {
        Post post = posts.get(postId);
        if (post == null) {
            return false;
        }

        // Only allow author to delete their own post
        if (!post.getAuthorUsername().equals(username)) {
            return false;
        }

        // Remove all replies associated with this post
        post.getReplies().forEach(reply -> replies.remove(reply.getReplyId()));

        // Remove the post
        posts.remove(postId);
        saveData();
        return true;
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    public boolean editPost(String postId, String username, String newContent) {
        Post post = posts.get(postId);
        if (post == null) {
            return false;
        }

        // Only allow author to edit their own post
        if (!post.getAuthorUsername().equals(username)) {
            return false;
        }

        post.editContent(newContent);
        saveData();
        return true;
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    public boolean editReply(String replyId, String username, String newContent) {
        Reply reply = replies.get(replyId);
        if (reply == null) {
            return false;
        }

        // Only allow author to edit their own reply
        if (!reply.getAuthorUsername().equals(username)) {
            return false;
        }

        reply.editContent(newContent);
        saveData();
        return true;
    }

    /**
     * User Story: As a student I can view all replies for a post so I can read the
     * conversation thread in order
     */
    public List<Reply> getRepliesForPost(String postId) {
        Post post = posts.get(postId);
        if (post == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(post.getReplies());
    }

    /**
     * Mark replies as read for a specific post
     */
    public void markPostRepliesAsRead(String postId, String username) {
        Post post = posts.get(postId);
        if (post != null && post.getAuthorUsername().equals(username)) {
            post.markRepliesAsRead();
        }
    }

    /**
     * Get a specific post by ID
     */
    public Post getPost(String postId) {
        return posts.get(postId);
    }

    /**
     * Check if a post exists
     */
    public boolean postExists(String postId) {
        return posts.containsKey(postId);
    }

    /**
     * Get total number of posts
     */
    public int getTotalPosts() {
        return posts.size();
    }

    /**
     * Save data to persistent storage
     */
    private void saveData() {
        storage.savePosts(posts);
        storage.saveReplies(replies);
    }
}

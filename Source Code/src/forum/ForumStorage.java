package forum;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/*******
 * <p> Title: ForumStorage Class </p>
 *
 * <p> Description: Handles persistent storage of forum posts and replies to files
 * so data persists between sessions. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation for persistence
 */
public class ForumStorage {
    private static final String POSTS_FILE = "forum_posts.db";
    private static final String REPLIES_FILE = "forum_replies.db";

    /**
     * Save posts to file
     */
    @SuppressWarnings("unchecked")
    public void savePosts(Map<String, Post> posts) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(POSTS_FILE))) {
            oos.writeObject(posts);
        } catch (IOException e) {
            System.err.println("Error saving posts: " + e.getMessage());
        }
    }

    /**
     * Load posts from file
     */
    @SuppressWarnings("unchecked")
    public Map<String, Post> loadPosts() {
        File file = new File(POSTS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(POSTS_FILE))) {
            return (Map<String, Post>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading posts: " + e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Save replies to file
     */
    public void saveReplies(Map<String, Reply> replies) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(REPLIES_FILE))) {
            oos.writeObject(replies);
        } catch (IOException e) {
            System.err.println("Error saving replies: " + e.getMessage());
        }
    }

    /**
     * Load replies from file
     */
    @SuppressWarnings("unchecked")
    public Map<String, Reply> loadReplies() {
        File file = new File(REPLIES_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(REPLIES_FILE))) {
            return (Map<String, Reply>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading replies: " + e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Clear all stored data (for testing purposes)
     */
    public void clearAllData() {
        new File(POSTS_FILE).delete();
        new File(REPLIES_FILE).delete();
    }
}

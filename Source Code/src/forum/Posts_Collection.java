package forum;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*******
 * <p> Title: Posts_Collection Class </p>
 *
 * <p> Description: Manages the collection of all forum posts with persistent storage. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Collection-based implementation
 */
public class Posts_Collection {
    private Map<String, Post> posts;
    private static final String POSTS_FILE = "forum_posts.db";

    public Posts_Collection() {
        this.posts = loadFromFile();
    }

    /**
     * Add a post to the collection
     */
    public void addPost(Post post) {
        posts.put(post.getPostId(), post);
        saveToFile();
    }

    /**
     * Remove a post from the collection
     */
    public boolean removePost(String postId) {
        if (posts.remove(postId) != null) {
            saveToFile();
            return true;
        }
        return false;
    }

    /**
     * Get a specific post by ID
     */
    public Post getPost(String postId) {
        return posts.get(postId);
    }

    /**
     * Get all posts
     */
    public List<Post> getAllPosts() {
        return new ArrayList<>(posts.values());
    }

    /**
     * Get posts by a specific user
     */
    public List<Post> getPostsByUser(String username) {
        return posts.values().stream()
                   .filter(post -> post.getAuthorUsername().equals(username))
                   .collect(Collectors.toList());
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
     * Update post in storage (called after editing)
     */
    public void updatePost() {
        saveToFile();
    }

    /**
     * Save posts to file
     */
    private void saveToFile() {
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
    private Map<String, Post> loadFromFile() {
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
     * Clear all posts (for testing)
     */
    public void clearAll() {
        posts.clear();
        new File(POSTS_FILE).delete();
    }
}

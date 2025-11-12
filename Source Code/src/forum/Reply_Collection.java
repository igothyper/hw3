package forum;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*******
 * <p> Title: Reply_Collection Class </p>
 *
 * <p> Description: Manages the collection of all forum replies with persistent storage. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Collection-based implementation
 */
public class Reply_Collection {
    private Map<String, Reply> replies;
    private static final String REPLIES_FILE = "forum_replies.db";

    public Reply_Collection() {
        this.replies = loadFromFile();
    }

    /**
     * Add a reply to the collection
     */
    public void addReply(Reply reply) {
        replies.put(reply.getReplyId(), reply);
        saveToFile();
    }

    /**
     * Remove a reply from the collection
     */
    public boolean removeReply(String replyId) {
        if (replies.remove(replyId) != null) {
            saveToFile();
            return true;
        }
        return false;
    }

    /**
     * Get a specific reply by ID
     */
    public Reply getReply(String replyId) {
        return replies.get(replyId);
    }

    /**
     * Get all replies for a specific post
     */
    public List<Reply> getRepliesForPost(String postId) {
        return replies.values().stream()
                     .filter(reply -> reply.getPostId().equals(postId))
                     .collect(Collectors.toList());
    }

    /**
     * Remove all replies for a specific post
     */
    public void removeRepliesForPost(String postId) {
        List<String> replyIdsToRemove = replies.values().stream()
            .filter(reply -> reply.getPostId().equals(postId))
            .map(Reply::getReplyId)
            .collect(Collectors.toList());

        replyIdsToRemove.forEach(replies::remove);
        saveToFile();
    }

    /**
     * Update reply in storage (called after editing)
     */
    public void updateReply() {
        saveToFile();
    }

    /**
     * Get total number of replies
     */
    public int getTotalReplies() {
        return replies.size();
    }

    /**
     * Save replies to file
     */
    private void saveToFile() {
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
    private Map<String, Reply> loadFromFile() {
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
     * Clear all replies (for testing)
     */
    public void clearAll() {
        replies.clear();
        new File(REPLIES_FILE).delete();
    }
}

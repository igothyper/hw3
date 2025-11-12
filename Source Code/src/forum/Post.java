package forum;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*******
 * <p> Title: Post Class </p>
 *
 * <p> Description: Represents a forum post or question that students can create
 * and reply to. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation for CRUD user stories
 */
public class Post implements Serializable {
    private static final long serialVersionUID = 1L;
    private String postId;
    private String authorUsername;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
    private List<Reply> replies;
    private boolean hasUnreadReplies;
    private PostType type; // STATEMENT or QUESTION
    private boolean isEdited;

    public enum PostType {
        STATEMENT, QUESTION
    }

    public Post(String postId, String authorUsername, String content, PostType type) {
        this.postId = postId;
        this.authorUsername = authorUsername;
        this.content = content;
        this.type = type;
        this.createdAt = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
        this.replies = new ArrayList<>();
        this.hasUnreadReplies = false;
        this.isEdited = false;
    }

    public void addReply(Reply reply) {
        replies.add(reply);
        hasUnreadReplies = true;
        lastModified = LocalDateTime.now();
    }

    public void editContent(String newContent) {
        this.content = newContent;
        this.lastModified = LocalDateTime.now();
        this.isEdited = true;
    }

    public void markRepliesAsRead() {
        hasUnreadReplies = false;
    }

    // Getters
    public String getPostId() { return postId; }
    public String getAuthorUsername() { return authorUsername; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModified() { return lastModified; }
    public List<Reply> getReplies() { return replies; }
    public boolean hasUnreadReplies() { return hasUnreadReplies; }
    public PostType getType() { return type; }
    public int getReplyCount() { return replies.size(); }
    public boolean isEdited() { return isEdited; }

    @Override
    public String toString() {
        String typeStr = type == PostType.QUESTION ? "[QUESTION]" : "[STATEMENT]";
        String editedStr = isEdited ? "[EDITED]" : "";
        return String.format("%s Post ID: %s | Author: %s | Posted: %s | Replies: %d %s %s\n%s",
                           typeStr, postId, authorUsername, createdAt, replies.size(),
                           hasUnreadReplies ? "[NEW REPLIES]" : "", editedStr, content);
    }
}

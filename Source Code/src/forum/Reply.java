package forum;

import java.io.Serializable;
import java.time.LocalDateTime;

/*******
 * <p> Title: Reply Class </p>
 *
 * <p> Description: Represents a reply to a forum post. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation for CRUD user stories
 */
public class Reply implements Serializable {
    private static final long serialVersionUID = 1L;
    private String replyId;
    private String postId;
    private String authorUsername;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
    private boolean isEdited;

    public Reply(String replyId, String postId, String authorUsername, String content) {
        this.replyId = replyId;
        this.postId = postId;
        this.authorUsername = authorUsername;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
        this.isEdited = false;
    }

    public void editContent(String newContent) {
        this.content = newContent;
        this.lastModified = LocalDateTime.now();
        this.isEdited = true;
    }

    // Getters
    public String getReplyId() { return replyId; }
    public String getPostId() { return postId; }
    public String getAuthorUsername() { return authorUsername; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModified() { return lastModified; }
    public boolean isEdited() { return isEdited; }

    @Override
    public String toString() {
        String editedStr = isEdited ? "[EDITED] " : "";
        return String.format("  Reply by %s | %s %s\n  %s",
                           authorUsername, createdAt, editedStr, content);
    }
}

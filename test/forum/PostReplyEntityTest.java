package forum;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class PostReplyEntityTest {

    @Test
    void addReplyMarksUnreadAndUpdatesTimestamp() {
        Post post = new Post("p123", "author1", "Need help with homework.", Post.PostType.QUESTION);
        LocalDateTime before = post.getLastModified();

        Reply reply = new Reply("r1", "p123", "helper", "Here's how you solve it.");
        post.addReply(reply);

        assertEquals(1, post.getReplyCount(), "Adding a reply should increment the reply count.");
        assertTrue(post.hasUnreadReplies(), "New replies should mark the post as having unread replies.");
        assertSame(reply, post.getReplies().get(0), "Reply should be stored in the post's reply list.");
        assertFalse(post.getLastModified().isBefore(before),
                "Adding a reply should not set the lastModified timestamp to a time before the previous value.");
    }

    @Test
    void markRepliesAsReadClearsUnreadFlag() {
        Post post = new Post("p234", "author2", "Discussion topic", Post.PostType.STATEMENT);
        post.addReply(new Reply("r2", "p234", "student", "Following along."));
        assertTrue(post.hasUnreadReplies(), "Unread flag should be true after adding a reply.");

        post.markRepliesAsRead();

        assertFalse(post.hasUnreadReplies(), "markRepliesAsRead should clear the unread flag.");
    }

    @Test
    void editContentMarksPostEditedAndUpdatesTimestamp() {
        Post post = new Post("p345", "author3", "Original content", Post.PostType.STATEMENT);
        LocalDateTime before = post.getLastModified();

        post.editContent("Updated content");

        assertEquals("Updated content", post.getContent(), "Content should reflect the edited value.");
        assertTrue(post.isEdited(), "Editing content should mark the post as edited.");
        assertFalse(post.getLastModified().isBefore(before),
                "Editing a post should update the lastModified timestamp to now or later.");
    }

    @Test
    void replyEditUpdatesContentAndTimestamp() {
        Reply reply = new Reply("r3", "p456", "responder", "Initial reply");
        LocalDateTime before = reply.getLastModified();

        reply.editContent("Edited reply");

        assertEquals("Edited reply", reply.getContent(), "Reply content should be updated.");
        assertTrue(reply.isEdited(), "Reply should be marked as edited after editing content.");
        assertFalse(reply.getLastModified().isBefore(before),
                "Editing a reply should update the lastModified timestamp to now or later.");
    }
}

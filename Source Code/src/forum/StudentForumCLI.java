package forum;

import java.util.List;
import java.util.Scanner;

/*******
 * <p> Title: StudentForumCLI Class </p>
 *
 * <p> Description: Command-line interface for student forum implementing
 * CRUD operations and input validation based on user stories. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation for CRUD user stories
 */
public class StudentForumCLI {
    private static ForumManager forumManager = new ForumManager(); // Shared forum instance with persistence
    private Scanner scanner;
    private String currentUsername;
    private boolean isRunning;

    public StudentForumCLI() {
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void start() {
        System.out.println("=== Student Discussion Forum ===");

        while (isRunning) {
            if (currentUsername == null) {
                login();
            } else {
                showMainMenu();
            }
        }
    }

    private void login() {
        System.out.print("\nEnter your username (or 'exit' to quit): ");
        String input = scanner.nextLine().trim();

        if (input.equalsIgnoreCase("exit")) {
            isRunning = false;
            System.out.println("Goodbye!");
            return;
        }

        if (input.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        currentUsername = input;
        System.out.println("Logged in as: " + currentUsername);
    }

    private void showMainMenu() {
        System.out.println("\n=== Forum Menu ===");
        System.out.println("1. Create a new post");
        System.out.println("2. View all posts");
        System.out.println("3. View my posts");
        System.out.println("4. View and reply to a post");
        System.out.println("5. Edit my post");
        System.out.println("6. Edit my reply");
        System.out.println("7. Delete my post");
        System.out.println("8. Logout (switch user)");
        System.out.println("9. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                createNewPost();
                break;
            case "2":
                viewAllPosts();
                break;
            case "3":
                viewMyPosts();
                break;
            case "4":
                viewAndReplyToPost();
                break;
            case "5":
                editMyPost();
                break;
            case "6":
                editMyReply();
                break;
            case "7":
                deleteMyPost();
                break;
            case "8":
                logout();
                break;
            case "9":
                isRunning = false;
                System.out.println("Exiting forumManager. Goodbye!");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private void logout() {
        System.out.println("Logging out " + currentUsername + "...");
        currentUsername = null;
        System.out.println("You have been logged out.");
    }

    /**
     * User Story: As a student I can post statements and questions and receive replies
     * so i can benefit from the insights and ideas of others
     */
    private void createNewPost() {
        System.out.println("\n=== Create New Post ===");
        System.out.println("1. Statement");
        System.out.println("2. Question");
        System.out.print("Select post type: ");

        String typeChoice = scanner.nextLine();
        Post.PostType type;

        if (typeChoice.equals("1")) {
            type = Post.PostType.STATEMENT;
        } else if (typeChoice.equals("2")) {
            type = Post.PostType.QUESTION;
        } else {
            System.out.println("Invalid type. Defaulting to statement.");
            type = Post.PostType.STATEMENT;
        }

        System.out.print("Enter your post content: ");
        String content = scanner.nextLine();

        // Input validation
        if (content.trim().isEmpty()) {
            System.out.println("Error: Post content cannot be empty.");
            return;
        }

        String postId = forumManager.createPost(currentUsername, content, type);
        System.out.println("Post created successfully! Post ID: " + postId);
    }

    /**
     * User Story: As a student i can see a list of posts so I do not ask already answered questions
     */
    private void viewAllPosts() {
        System.out.println("\n=== All Posts ===");
        List<Post> allPosts = forumManager.getAllPosts();

        if (allPosts.isEmpty()) {
            System.out.println("No posts available.");
            return;
        }

        for (int i = 0; i < allPosts.size(); i++) {
            Post post = allPosts.get(i);
            System.out.println("\n" + (i + 1) + ". " + post);

            // Show replies if they exist
            List<Reply> replies = forumManager.getRepliesForPost(post.getPostId());
            if (!replies.isEmpty()) {
                System.out.println("\n   === Replies (" + replies.size() + ") ===");
                for (int j = 0; j < replies.size(); j++) {
                    System.out.println("   " + (j + 1) + ". " + replies.get(j));
                }
            }

            System.out.println("----------------------------------------");
        }
    }

    /**
     * User Story: As a student I can see the posts I've made and which ones have replies
     * and if i have read the replies yet
     */
    private void viewMyPosts() {
        System.out.println("\n=== My Posts ===");
        List<Post> myPosts = forumManager.getPostsByUser(currentUsername);

        if (myPosts.isEmpty()) {
            System.out.println("You haven't created any posts yet.");
            return;
        }

        for (int i = 0; i < myPosts.size(); i++) {
            Post post = myPosts.get(i);
            System.out.println("\n" + (i + 1) + ". " + post);
            if (post.getReplyCount() > 0) {
                System.out.println("   This post has " + post.getReplyCount() + " reply/replies.");
                if (post.hasUnreadReplies()) {
                    System.out.println("   [UNREAD REPLIES]");
                }
            }
            System.out.println("----------------------------------------");
        }
    }

    /**
     * User Story: As a student I can view all replies for a post so I can read the
     * conversation thread in order
     */
    private void viewAndReplyToPost() {
        System.out.print("\nEnter Post ID: ");
        String postId = scanner.nextLine();

        Post post = forumManager.getPost(postId);
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }

        System.out.println("\n=== Post Details ===");
        System.out.println(post);

        List<Reply> replies = forumManager.getRepliesForPost(postId);
        if (!replies.isEmpty()) {
            System.out.println("\n=== Replies ===");
            for (int i = 0; i < replies.size(); i++) {
                System.out.println("\n" + (i + 1) + ". " + replies.get(i));
            }
        } else {
            System.out.println("\nNo replies yet.");
        }

        // Mark as read if this is the user's post
        if (post.getAuthorUsername().equals(currentUsername)) {
            forumManager.markPostRepliesAsRead(postId, currentUsername);
        }

        System.out.print("\nWould you like to reply to this post? (yes/no): ");
        String replyChoice = scanner.nextLine();

        if (replyChoice.equalsIgnoreCase("yes")) {
            System.out.print("Enter your reply: ");
            String replyContent = scanner.nextLine();

            // Input validation
            if (replyContent.trim().isEmpty()) {
                System.out.println("Error: Reply content cannot be empty.");
                return;
            }

            String replyId = forumManager.createReply(currentUsername, postId, replyContent);
            if (replyId != null) {
                System.out.println("Reply posted successfully! Reply ID: " + replyId);
            } else {
                System.out.println("Error posting reply.");
            }
        }
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    private void editMyPost() {
        System.out.print("\nEnter Post ID to edit: ");
        String postId = scanner.nextLine();

        Post post = forumManager.getPost(postId);
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }

        if (!post.getAuthorUsername().equals(currentUsername)) {
            System.out.println("Error: You can only edit your own posts.");
            return;
        }

        System.out.println("\nCurrent content:");
        System.out.println(post.getContent());

        System.out.print("\nEnter new content: ");
        String newContent = scanner.nextLine();

        // Input validation
        if (newContent.trim().isEmpty()) {
            System.out.println("Error: Post content cannot be empty.");
            return;
        }

        if (forumManager.editPost(postId, currentUsername, newContent)) {
            System.out.println("Post edited successfully!");
        } else {
            System.out.println("Error editing post.");
        }
    }

    /**
     * User Story: As a student I can edit my own post or reply after posting to correct mistakes.
     */
    private void editMyReply() {
        System.out.print("\nEnter Reply ID to edit: ");
        String replyId = scanner.nextLine();

        System.out.print("Enter new content: ");
        String newContent = scanner.nextLine();

        // Input validation
        if (newContent.trim().isEmpty()) {
            System.out.println("Error: Reply content cannot be empty.");
            return;
        }

        if (forumManager.editReply(replyId, currentUsername, newContent)) {
            System.out.println("Reply edited successfully!");
        } else {
            System.out.println("Error: Reply not found or you don't have permission to edit it.");
        }
    }

    /**
     * User Story: As a student I can delete one of my posts, with an are you sure confirmation.
     */
    private void deleteMyPost() {
        System.out.print("\nEnter Post ID to delete: ");
        String postId = scanner.nextLine();

        Post post = forumManager.getPost(postId);
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }

        if (!post.getAuthorUsername().equals(currentUsername)) {
            System.out.println("Error: You can only delete your own posts.");
            return;
        }

        System.out.println("\nPost to delete:");
        System.out.println(post.getContent());

        System.out.print("\nAre you sure you want to delete this post? (yes/no): ");
        String confirmation = scanner.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            if (forumManager.deletePost(postId, currentUsername)) {
                System.out.println("Post deleted successfully!");
            } else {
                System.out.println("Error deleting post.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    public static void main(String[] args) {
        StudentForumCLI cli = new StudentForumCLI();
        cli.start();
    }
}

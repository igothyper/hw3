package cli;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: UserManagementCLI Class </p>
 *
 * <p> Description: Command-line interface for user management system implementing
 * user stories including password reset, OTP authentication, account management,
 * and administrative functions. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial implementation with user stories
 */
public class UserManagementCLI {

    private Database database;
    private Scanner scanner;
    private String currentUsername;
    private boolean isLoggedIn;

    public UserManagementCLI() {
        this.database = new Database();
        this.scanner = new Scanner(System.in);
        this.isLoggedIn = false;
    }

    public void start() {
        try {
            database.connectToDatabase();
            System.out.println("=== User Management System ===");
            System.out.println("Connected to database successfully!");

            // Check if database is empty (first run)
            if (database.isDatabaseEmpty()) {
                setupFirstAdmin();
            }

            mainLoop();

        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
        } finally {
            scanner.close();
            database.closeConnection();
        }
    }

    private void setupFirstAdmin() {
        System.out.println("\n=== First Time Setup ===");
        System.out.println("No users in database. Setting up first admin account.");

        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();

        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter email address: ");
        String email = scanner.nextLine();

        User admin = new User(username, password, firstName, "", lastName, "", email, true, false, false);

        try {
            database.register(admin);
            System.out.println("Admin account created successfully!");
        } catch (SQLException e) {
            System.err.println("Error creating admin account: " + e.getMessage());
        }
    }

    private void mainLoop() {
        while (true) {
            if (!isLoggedIn) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showLoginMenu() {
        System.out.println("\n=== Login Menu ===");
        System.out.println("1. Login with username/password");
        System.out.println("2. Login with OTP");
        System.out.println("3. Create account with invitation code");
        System.out.println("4. Request password reset");
        System.out.println("5. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                loginWithPassword();
                break;
            case "2":
                loginWithOTP();
                break;
            case "3":
                createAccountWithInvitation();
                break;
            case "4":
                requestPasswordReset();
                break;
            case "5":
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("Logged in as: " + currentUsername);
        System.out.println("1. View my profile");
        System.out.println("2. Update my information");
        System.out.println("3. Change password");

        if (database.getCurrentAdminRole()) {
            System.out.println("4. [Admin] Invite new user");
            System.out.println("5. [Admin] List all users");
            System.out.println("6. [Admin] Delete user account");
            System.out.println("7. [Admin] Reset user password");
            System.out.println("8. [Admin] Manage user roles");
        }

        System.out.println("9. Logout");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                viewProfile();
                break;
            case "2":
                updateInformation();
                break;
            case "3":
                changePassword();
                break;
            case "4":
                if (database.getCurrentAdminRole()) inviteNewUser();
                else System.out.println("Admin access required.");
                break;
            case "5":
                if (database.getCurrentAdminRole()) listAllUsers();
                else System.out.println("Admin access required.");
                break;
            case "6":
                if (database.getCurrentAdminRole()) deleteUserAccount();
                else System.out.println("Admin access required.");
                break;
            case "7":
                if (database.getCurrentAdminRole()) resetUserPassword();
                else System.out.println("Admin access required.");
                break;
            case "8":
                if (database.getCurrentAdminRole()) manageUserRoles();
                else System.out.println("Admin access required.");
                break;
            case "9":
                logout();
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    // User Story 1: Login with username/password
    private void loginWithPassword() {
        System.out.print("\nEnter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Check if user is active
        if (!database.isUserActive(username)) {
            System.out.println("This account has been deactivated. Please contact an administrator.");
            return;
        }

        User user = new User(username, password, "", "", "", "", "", false, false, false);

        boolean loginSuccess = false;

        // Try different login methods based on roles
        if (database.loginAdmin(user)) {
            loginSuccess = true;
            database.getUserAccountDetails(username);
        } else if (database.loginRole1(user)) {
            loginSuccess = true;
            database.getUserAccountDetails(username);
        } else if (database.loginRole2(user)) {
            loginSuccess = true;
            database.getUserAccountDetails(username);
        }

        if (loginSuccess) {
            currentUsername = username;
            isLoggedIn = true;
            System.out.println("Login successful! Welcome " + database.getCurrentFirstName());
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    // User Story 2: Login with OTP
    private void loginWithOTP() {
        System.out.print("\nEnter username: ");
        String username = scanner.nextLine();

        if (!database.doesUserExist(username)) {
            System.out.println("User does not exist.");
            return;
        }

        if (!database.isUserActive(username)) {
            System.out.println("This account has been deactivated.");
            return;
        }

        System.out.print("Enter OTP: ");
        String otp = scanner.nextLine();

        if (database.loginWithOTP(username, otp)) {
            currentUsername = username;
            isLoggedIn = true;
            database.getUserAccountDetails(username);
            System.out.println("Login successful with OTP! Welcome " + database.getCurrentFirstName());
        } else {
            System.out.println("Invalid or expired OTP.");
        }
    }

    // User Story 3: Create account with invitation code
    private void createAccountWithInvitation() {
        System.out.print("\nEnter invitation code: ");
        String code = scanner.nextLine();

        if (!database.isInvitationCodeValid(code)) {
            System.out.println("Invalid or expired invitation code.");
            return;
        }

        String email = database.getEmailAddressUsingCode(code);
        String role = database.getRoleGivenAnInvitationCode(code);

        System.out.println("Creating account for email: " + email);
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        if (database.doesUserExist(username)) {
            System.out.println("Username already exists. Please choose another.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter middle name (optional): ");
        String middleName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter preferred first name (optional): ");
        String preferredFirstName = scanner.nextLine();

        boolean isAdmin = role.equalsIgnoreCase("admin");
        boolean isRole1 = role.equalsIgnoreCase("role1") || role.equalsIgnoreCase("student");
        boolean isRole2 = role.equalsIgnoreCase("role2") || role.equalsIgnoreCase("staff");

        User newUser = new User(username, password, firstName, middleName, lastName,
                               preferredFirstName, email, isAdmin, isRole1, isRole2);

        try {
            database.register(newUser);
            database.removeInvitationAfterUse(code);
            System.out.println("Account created successfully!");
        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
        }
    }

    // User Story 4: Request password reset
    private void requestPasswordReset() {
        System.out.print("\nEnter your email address: ");
        String email = scanner.nextLine();

        String username = database.getUsernameByEmail(email);

        if (username == null) {
            System.out.println("No account found with that email address.");
            return;
        }

        if (!database.isUserActive(username)) {
            System.out.println("This account has been deactivated.");
            return;
        }

        // Generate OTP
        String otp = UUID.randomUUID().toString().substring(0, 8);
        database.createOneTimePassword(username, otp);

        System.out.println("\n=== Password Reset OTP Generated ===");
        System.out.println("OTP for password reset: " + otp);
        System.out.println("(In production, this would be sent via email)");
        System.out.println("This OTP is valid for 24 hours.");

        // Allow immediate password reset with OTP
        System.out.print("\nEnter the OTP to reset your password: ");
        String enteredOTP = scanner.nextLine();

        if (database.isOneTimePasswordValid(username, enteredOTP)) {
            System.out.print("Enter new password: ");
            String newPassword = scanner.nextLine();

            String hashedPassword = database.hashPassword(newPassword);
            database.updatePassword(username, hashedPassword);
            database.removeOneTimePassword(username);

            System.out.println("Password reset successfully!");
        } else {
            System.out.println("Invalid OTP. Please try again.");
        }
    }

    // User Story 5: Invite new user (Admin only)
    private void inviteNewUser() {
        System.out.print("\nEnter email address to invite: ");
        String email = scanner.nextLine();

        if (database.emailaddressHasBeenUsed(email)) {
            System.out.println("An invitation has already been sent to this email address.");
            return;
        }

        System.out.println("Select role for new user:");
        System.out.println("1. Admin");
        System.out.println("2. Role1 (Student)");
        System.out.println("3. Role2 (Staff)");
        System.out.print("Choose role: ");

        String roleChoice = scanner.nextLine();
        String role = "";

        switch (roleChoice) {
            case "1":
                role = "admin";
                break;
            case "2":
                role = "role1";
                break;
            case "3":
                role = "role2";
                break;
            default:
                System.out.println("Invalid role selection.");
                return;
        }

        String code = database.generateInvitationCode(email, role);
        System.out.println("\n=== Invitation Code Generated ===");
        System.out.println("Invitation code: " + code);
        System.out.println("Email: " + email);
        System.out.println("Role: " + role);
        System.out.println("Valid for 7 days");
        System.out.println("(In production, this would be sent via email)");
    }

    // User Story 6: List all users (Admin only)
    private void listAllUsers() {
        System.out.println("\n=== All Active Users ===");
        List<String> users = database.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            for (int i = 0; i < users.size(); i++) {
                System.out.println((i + 1) + ". " + users.get(i));
            }
        }
    }

    // User Story 7: Delete user account (Admin only)
    private void deleteUserAccount() {
        System.out.print("\nEnter username to delete: ");
        String usernameToDelete = scanner.nextLine();

        if (!database.doesUserExist(usernameToDelete)) {
            System.out.println("User does not exist.");
            return;
        }

        if (usernameToDelete.equals(currentUsername)) {
            System.out.println("You cannot delete your own account.");
            return;
        }

        // Check if user is admin
        database.getUserAccountDetails(usernameToDelete);
        if (database.getCurrentAdminRole() && database.getAdminCount() <= 1) {
            System.out.println("Cannot delete the last admin account. System must have at least one admin.");
            return;
        }

        System.out.print("Are you sure you want to delete user '" + usernameToDelete + "'? (yes/no): ");
        String confirmation = scanner.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            database.softDeleteUser(usernameToDelete);
            System.out.println("User account deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // User Story 8: Reset user password (Admin only)
    private void resetUserPassword() {
        System.out.print("\nEnter username to reset password: ");
        String username = scanner.nextLine();

        if (!database.doesUserExist(username)) {
            System.out.println("User does not exist.");
            return;
        }

        if (!database.isUserActive(username)) {
            System.out.println("This account has been deactivated.");
            return;
        }

        // Generate OTP for password reset
        String otp = UUID.randomUUID().toString().substring(0, 8);
        database.createOneTimePassword(username, otp);

        System.out.println("\n=== OTP Generated for User ===");
        System.out.println("OTP: " + otp);
        System.out.println("(In production, this would be sent to the user's email)");
        System.out.println("User can use this OTP to login and set a new password.");
    }

    // View current user's profile
    private void viewProfile() {
        System.out.println("\n=== My Profile ===");
        System.out.println("Username: " + database.getCurrentUsername());
        System.out.println("First Name: " + database.getCurrentFirstName());
        System.out.println("Middle Name: " + database.getCurrentMiddleName());
        System.out.println("Last Name: " + database.getCurrentLastName());
        System.out.println("Preferred First Name: " + database.getCurrentPreferredFirstName());
        System.out.println("Email: " + database.getCurrentEmailAddress());

        System.out.print("Roles: ");
        if (database.getCurrentAdminRole()) System.out.print("Admin ");
        if (database.getCurrentNewRole1()) System.out.print("Student ");
        if (database.getCurrentNewRole2()) System.out.print("Staff ");
        System.out.println();
    }

    // Update user information
    private void updateInformation() {
        System.out.println("\n=== Update Information ===");
        System.out.println("1. Update first name");
        System.out.println("2. Update middle name");
        System.out.println("3. Update last name");
        System.out.println("4. Update preferred first name");
        System.out.println("5. Update email address");
        System.out.println("6. Back to main menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                System.out.print("Enter new first name: ");
                String firstName = scanner.nextLine();
                database.updateFirstName(currentUsername, firstName);
                System.out.println("First name updated successfully.");
                break;
            case "2":
                System.out.print("Enter new middle name: ");
                String middleName = scanner.nextLine();
                database.updateMiddleName(currentUsername, middleName);
                System.out.println("Middle name updated successfully.");
                break;
            case "3":
                System.out.print("Enter new last name: ");
                String lastName = scanner.nextLine();
                database.updateLastName(currentUsername, lastName);
                System.out.println("Last name updated successfully.");
                break;
            case "4":
                System.out.print("Enter new preferred first name: ");
                String preferredFirstName = scanner.nextLine();
                database.updatePreferredFirstName(currentUsername, preferredFirstName);
                System.out.println("Preferred first name updated successfully.");
                break;
            case "5":
                System.out.print("Enter new email address: ");
                String email = scanner.nextLine();
                database.updateEmailAddress(currentUsername, email);
                System.out.println("Email address updated successfully.");
                break;
            case "6":
                return;
            default:
                System.out.println("Invalid option.");
        }
    }

    // Change password
    private void changePassword() {
        System.out.print("\nEnter current password: ");
        String currentPassword = scanner.nextLine();

        // Verify current password
        User user = new User(currentUsername, currentPassword, "", "", "", "", "",
                           database.getCurrentAdminRole(), database.getCurrentNewRole1(),
                           database.getCurrentNewRole2());

        boolean verified = false;
        if (database.getCurrentAdminRole() && database.loginAdmin(user)) verified = true;
        else if (database.getCurrentNewRole1() && database.loginRole1(user)) verified = true;
        else if (database.getCurrentNewRole2() && database.loginRole2(user)) verified = true;

        if (!verified) {
            System.out.println("Current password is incorrect.");
            return;
        }

        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine();

        System.out.print("Confirm new password: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        String hashedPassword = database.hashPassword(newPassword);
        database.updatePassword(currentUsername, hashedPassword);
        System.out.println("Password changed successfully.");
    }

    // Manage user roles (Admin only)
    private void manageUserRoles() {
        System.out.print("\nEnter username to manage roles: ");
        String username = scanner.nextLine();

        if (!database.doesUserExist(username)) {
            System.out.println("User does not exist.");
            return;
        }

        if (!database.isUserActive(username)) {
            System.out.println("This account has been deactivated.");
            return;
        }

        database.getUserAccountDetails(username);

        System.out.println("\nCurrent roles for " + username + ":");
        System.out.println("Admin: " + database.getCurrentAdminRole());
        System.out.println("Role1 (Student): " + database.getCurrentNewRole1());
        System.out.println("Role2 (Staff): " + database.getCurrentNewRole2());

        System.out.println("\n1. Toggle Admin role");
        System.out.println("2. Toggle Role1 (Student)");
        System.out.println("3. Toggle Role2 (Staff)");
        System.out.println("4. Back to main menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                boolean newAdminValue = !database.getCurrentAdminRole();
                if (database.updateUserRole(username, "Admin", String.valueOf(newAdminValue))) {
                    System.out.println("Admin role updated successfully.");
                } else {
                    System.out.println("Cannot remove admin role. At least one admin must remain.");
                }
                break;
            case "2":
                boolean newRole1Value = !database.getCurrentNewRole1();
                database.updateUserRole(username, "Role1", String.valueOf(newRole1Value));
                System.out.println("Role1 updated successfully.");
                break;
            case "3":
                boolean newRole2Value = !database.getCurrentNewRole2();
                database.updateUserRole(username, "Role2", String.valueOf(newRole2Value));
                System.out.println("Role2 updated successfully.");
                break;
            case "4":
                return;
            default:
                System.out.println("Invalid option.");
        }

        // Reload user account to get back to current user
        database.getUserAccountDetails(currentUsername);
    }

    // Logout
    private void logout() {
        database.clearSession();
        currentUsername = null;
        isLoggedIn = false;
        System.out.println("Logged out successfully.");
    }

    public static void main(String[] args) {
        UserManagementCLI cli = new UserManagementCLI();
        cli.start();
    }
}

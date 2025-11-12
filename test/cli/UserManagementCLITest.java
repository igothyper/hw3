package cli;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: UserManagementCLITest Class </p>
 *
 * <p> Description: JUnit test cases for user management system implementing
 * test cases for user stories including password reset, OTP authentication,
 * account management, and administrative functions. </p>
 *
 * <p> Copyright: Pranav Kondapalli © 2025 </p>
 *
 * @author Pranav Kondapalli
 *
 * @version 1.00		2025-10-17 Initial test implementation
 */
class UserManagementCLITest {

    private Database database;

    @BeforeEach
    void setUp() throws SQLException {
        database = new Database();
        database.connectToDatabase();
    }

    @AfterEach
    void tearDown() {
        database.closeConnection();
    }

    // Test Case 1: First Admin Setup
    @Test
    void testFirstAdminSetup() throws SQLException {
        assertTrue(database.isDatabaseEmpty(), "Database should be empty initially");

        User admin = new User("admin", "password123", "John", "", "Doe", "",
                            "admin@example.com", true, false, false);
        database.register(admin);

        assertFalse(database.isDatabaseEmpty(), "Database should not be empty after registration");
        assertTrue(database.doesUserExist("admin"), "Admin user should exist");
        assertEquals(1, database.getNumberOfUsers(), "Should have exactly 1 user");
    }

    // Test Case 2: User Login with Password
    @Test
    void testUserLoginWithPassword() throws SQLException {
        // Create a test user
        User testUser = new User("testuser", "password123", "Jane", "", "Smith", "",
                                "jane@example.com", false, true, false);
        database.register(testUser);

        // Test successful login
        User loginAttempt = new User("testuser", "password123", "", "", "", "", "",
                                    false, false, false);
        assertTrue(database.loginRole1(loginAttempt), "Login should succeed with correct password");

        // Test failed login with wrong password
        User wrongPassword = new User("testuser", "wrongpassword", "", "", "", "", "",
                                     false, false, false);
        assertFalse(database.loginRole1(wrongPassword), "Login should fail with wrong password");
    }

    // Test Case 3: OTP Generation and Login
    @Test
    void testOTPLoginFlow() throws SQLException {
        // Create a test user
        User testUser = new User("otpuser", "password123", "Bob", "", "Johnson", "",
                                "bob@example.com", false, true, false);
        database.register(testUser);

        // Generate OTP
        String otp = "test1234";
        database.createOneTimePassword("otpuser", otp);

        // Test valid OTP
        assertTrue(database.isOneTimePasswordValid("otpuser", otp),
                  "OTP should be valid");

        // Test invalid OTP
        assertFalse(database.isOneTimePasswordValid("otpuser", "wrongotp"),
                   "Wrong OTP should be invalid");

        // Test OTP login
        assertTrue(database.loginWithOTP("otpuser", otp),
                  "Login with valid OTP should succeed");

        // OTP should be removed after use
        assertFalse(database.isOneTimePasswordValid("otpuser", otp),
                   "OTP should be invalid after use");
    }

    // Test Case 4: Invitation Code Generation and Validation
    @Test
    void testInvitationCodeFlow() throws SQLException {
        // Setup admin user first
        User admin = new User("admin", "password123", "Admin", "", "User", "",
                            "admin@example.com", true, false, false);
        database.register(admin);

        // Generate invitation code
        String invitationCode = database.generateInvitationCode("newuser@example.com", "role1");
        assertNotNull(invitationCode, "Invitation code should be generated");
        assertEquals(6, invitationCode.length(), "Invitation code should be 6 characters");

        // Validate invitation code
        assertTrue(database.isInvitationCodeValid(invitationCode),
                  "Invitation code should be valid");

        // Get email and role from code
        assertEquals("newuser@example.com", database.getEmailAddressUsingCode(invitationCode),
                    "Email should match");
        assertEquals("role1", database.getRoleGivenAnInvitationCode(invitationCode),
                    "Role should match");

        // Create user with invitation code
        User newUser = new User("newuser", "password123", "New", "", "User", "",
                               "newuser@example.com", false, true, false);
        database.register(newUser);

        // Remove invitation code
        database.removeInvitationAfterUse(invitationCode);
        assertFalse(database.isInvitationCodeValid(invitationCode),
                   "Invitation code should be invalid after use");
    }

    // Test Case 5: Password Reset Flow
    @Test
    void testPasswordReset() throws SQLException {
        // Create test user
        User testUser = new User("resetuser", "oldpassword", "Reset", "", "User", "",
                                "reset@example.com", false, true, false);
        database.register(testUser);

        // Test login with old password
        User oldLogin = new User("resetuser", "oldpassword", "", "", "", "", "",
                                false, false, false);
        assertTrue(database.loginRole1(oldLogin), "Should login with old password");

        // Generate OTP for password reset
        String otp = "reset123";
        database.createOneTimePassword("resetuser", otp);

        // Verify OTP
        assertTrue(database.isOneTimePasswordValid("resetuser", otp),
                  "OTP should be valid");

        // Update password
        String newHashedPassword = database.hashPassword("newpassword");
        database.updatePassword("resetuser", newHashedPassword);

        // Remove OTP
        database.removeOneTimePassword("resetuser");

        // Test login with new password
        User newLogin = new User("resetuser", "newpassword", "", "", "", "", "",
                                false, false, false);
        assertTrue(database.loginRole1(newLogin), "Should login with new password");

        // Test that old password no longer works
        assertFalse(database.loginRole1(oldLogin), "Should not login with old password");
    }

    // Test Case 6: List All Users
    @Test
    void testListAllUsers() throws SQLException {
        // Create multiple users
        User user1 = new User("user1", "pass1", "First", "", "User", "",
                             "user1@example.com", true, false, false);
        User user2 = new User("user2", "pass2", "Second", "", "User", "",
                             "user2@example.com", false, true, false);
        User user3 = new User("user3", "pass3", "Third", "", "User", "",
                             "user3@example.com", false, false, true);

        database.register(user1);
        database.register(user2);
        database.register(user3);

        // Get all users
        var userList = database.getAllUsers();
        assertEquals(3, userList.size(), "Should have 3 active users");
    }

    // Test Case 7: Delete User Account (Soft Delete)
    @Test
    void testSoftDeleteUser() throws SQLException {
        // Create test user
        User testUser = new User("deleteuser", "password123", "Delete", "", "User", "",
                                "delete@example.com", false, true, false);
        database.register(testUser);

        // Verify user exists and is active
        assertTrue(database.doesUserExist("deleteuser"), "User should exist");
        assertTrue(database.isUserActive("deleteuser"), "User should be active");

        // Soft delete user
        database.softDeleteUser("deleteuser");

        // Verify user still exists but is inactive
        assertTrue(database.doesUserExist("deleteuser"), "User should still exist");
        assertFalse(database.isUserActive("deleteuser"), "User should be inactive");

        // Verify inactive user cannot login
        User loginAttempt = new User("deleteuser", "password123", "", "", "", "", "",
                                    false, false, false);
        assertFalse(database.loginRole1(loginAttempt), "Inactive user should not be able to login");
    }

    // Test Case 8: Admin Role Restriction (Cannot Delete Last Admin)
    @Test
    void testCannotDeleteLastAdmin() throws SQLException {
        // Create single admin user
        User admin = new User("admin", "password123", "Admin", "", "User", "",
                            "admin@example.com", true, false, false);
        database.register(admin);

        // Check admin count
        assertEquals(1, database.getAdminCount(), "Should have 1 admin");

        // Verify cannot remove admin role
        assertFalse(database.canRemoveAdminRole("admin"),
                   "Should not be able to remove last admin role");
    }

    // Test Case 9: Multiple Admin Protection
    @Test
    void testMultipleAdminProtection() throws SQLException {
        // Create two admin users
        User admin1 = new User("admin1", "password123", "Admin", "One", "User", "",
                              "admin1@example.com", true, false, false);
        User admin2 = new User("admin2", "password123", "Admin", "Two", "User", "",
                              "admin2@example.com", true, false, false);

        database.register(admin1);
        database.register(admin2);

        // Check admin count
        assertEquals(2, database.getAdminCount(), "Should have 2 admins");

        // Verify can remove admin role from one admin
        assertTrue(database.canRemoveAdminRole("admin1"),
                  "Should be able to remove admin role when multiple admins exist");

        // Remove admin role from admin1
        database.updateUserRole("admin1", "Admin", "false");

        // Check admin count after removal
        assertEquals(1, database.getAdminCount(), "Should have 1 admin after removal");

        // Verify cannot remove last admin role
        assertFalse(database.canRemoveAdminRole("admin2"),
                   "Should not be able to remove last admin role");
    }

    // Test Case 10: Role Management
    @Test
    void testRoleManagement() throws SQLException {
        // Create user with one role
        User testUser = new User("roleuser", "password123", "Role", "", "User", "",
                                "role@example.com", false, true, false);
        database.register(testUser);

        // Get user account details
        database.getUserAccountDetails("roleuser");

        // Verify initial roles
        assertFalse(database.getCurrentAdminRole(), "Should not be admin initially");
        assertTrue(database.getCurrentNewRole1(), "Should have Role1 initially");
        assertFalse(database.getCurrentNewRole2(), "Should not have Role2 initially");

        // Add Role2
        database.updateUserRole("roleuser", "Role2", "true");
        database.getUserAccountDetails("roleuser");
        assertTrue(database.getCurrentNewRole2(), "Should have Role2 after update");

        // Remove Role1
        database.updateUserRole("roleuser", "Role1", "false");
        database.getUserAccountDetails("roleuser");
        assertFalse(database.getCurrentNewRole1(), "Should not have Role1 after removal");
    }

    // Test Case 11: Update User Information
    @Test
    void testUpdateUserInformation() throws SQLException {
        // Create test user
        User testUser = new User("updateuser", "password123", "Original", "Middle", "Name",
                                "Nick", "original@example.com", false, true, false);
        database.register(testUser);

        // Update first name
        database.updateFirstName("updateuser", "Updated");
        assertEquals("Updated", database.getFirstName("updateuser"),
                    "First name should be updated");

        // Update middle name
        database.updateMiddleName("updateuser", "NewMiddle");
        assertEquals("NewMiddle", database.getMiddleName("updateuser"),
                    "Middle name should be updated");

        // Update last name
        database.updateLastName("updateuser", "NewLast");
        assertEquals("NewLast", database.getLastName("updateuser"),
                    "Last name should be updated");

        // Update email
        database.updateEmailAddress("updateuser", "newemail@example.com");
        assertEquals("newemail@example.com", database.getEmailAddress("updateuser"),
                    "Email should be updated");
    }

    // Test Case 12: Password Hashing
    @Test
    void testPasswordHashing() {
        String password = "testpassword123";
        String hash1 = database.hashPassword(password);
        String hash2 = database.hashPassword(password);

        // Same password should produce same hash
        assertEquals(hash1, hash2, "Same password should produce same hash");

        // Verify password against hash
        assertTrue(database.verifyPassword(password, hash1),
                  "Password should verify against its hash");

        // Wrong password should not verify
        assertFalse(database.verifyPassword("wrongpassword", hash1),
                   "Wrong password should not verify");
    }

    // Test Case 13: Multiple Role Login
    @Test
    void testMultipleRoleLogin() throws SQLException {
        // Create user with multiple roles
        User multiRoleUser = new User("multirole", "password123", "Multi", "", "Role", "",
                                     "multi@example.com", true, true, true);
        database.register(multiRoleUser);

        // Test login as different roles
        User loginAttempt = new User("multirole", "password123", "", "", "", "", "",
                                    false, false, false);

        assertTrue(database.loginAdmin(loginAttempt), "Should login as admin");
        assertTrue(database.loginRole1(loginAttempt), "Should login as role1");
        assertTrue(database.loginRole2(loginAttempt), "Should login as role2");
    }

    // Test Case 14: Email Lookup
    @Test
    void testEmailLookup() throws SQLException {
        // Create test user
        User testUser = new User("emailuser", "password123", "Email", "", "User", "",
                                "unique@example.com", false, true, false);
        database.register(testUser);

        // Test email lookup
        String username = database.getUsernameByEmail("unique@example.com");
        assertEquals("emailuser", username, "Should find username by email");

        // Test non-existent email
        String notFound = database.getUsernameByEmail("notfound@example.com");
        assertNull(notFound, "Should return null for non-existent email");
    }

    // Test Case 15: Session Management
    @Test
    void testSessionManagement() throws SQLException {
        // Create and login user
        User testUser = new User("sessionuser", "password123", "Session", "", "User", "",
                                "session@example.com", true, false, false);
        database.register(testUser);

        // Get user account details (simulates login)
        database.getUserAccountDetails("sessionuser");

        // Verify session data
        assertEquals("sessionuser", database.getCurrentUsername(),
                    "Current username should be set");
        assertEquals("Session", database.getCurrentFirstName(),
                    "Current first name should be set");

        // Clear session
        database.clearSession();

        // Verify session is cleared
        assertNull(database.getCurrentUsername(), "Session should be cleared");
        assertNull(database.getCurrentFirstName(), "Session data should be cleared");
    }
}

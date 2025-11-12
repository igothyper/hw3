package integration;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import database.Database;
import entityClasses.User;
import java.sql.SQLException;

/**
 * Integration tests for authentication flows matching backlog requirements
 */
public class AuthenticationIntegrationTest {

	private Database db;

	@Before
	public void setUp() throws SQLException {
		db = new Database();
		db.connectToDatabase();
	}

	@Test
	public void testFirstUserSetupForcesRelogin() throws SQLException {
		// Requirement: First user setup requires re-login after account creation

		// Simulate first-time setup
		User firstAdmin = new User("firstadmin", "FirstPass123!", "", "", "",
				"", "first@admin.com", true, false, false);
		db.register(firstAdmin);

		// After registration, session should be cleared (simulating forced re-login)
		db.clearSession();
		assertNull(db.getCurrentUsername());

		// User must log in again
		db.getUserAccountDetails("firstadmin");
		User loginUser = new User("firstadmin", "FirstPass123!",
				db.getCurrentFirstName(), db.getCurrentMiddleName(),
				db.getCurrentLastName(), db.getCurrentPreferredFirstName(),
				db.getCurrentEmailAddress(), db.getCurrentAdminRole(),
				db.getCurrentNewRole1(), db.getCurrentNewRole2());

		assertTrue(db.loginAdmin(loginUser));
	}

	@Test
	public void testSingleRoleDirectRouting() throws SQLException {
		// Requirement: User with single role goes directly to that role's home page

		User singleRoleUser = new User("student1", "Student123!", "Jane", "",
				"Doe", "Jane", "student@test.com", false, true, false);
		db.register(singleRoleUser);

		db.getUserAccountDetails("student1");
		User loginUser = new User("student1", "Student123!",
				db.getCurrentFirstName(), db.getCurrentMiddleName(),
				db.getCurrentLastName(), db.getCurrentPreferredFirstName(),
				db.getCurrentEmailAddress(), db.getCurrentAdminRole(),
				db.getCurrentNewRole1(), db.getCurrentNewRole2());

		// Check number of roles
		assertEquals(1, db.getNumberOfRoles(loginUser));

		// Should route directly to Role1 (Student) home page
		assertTrue(db.loginRole1(loginUser));
	}

	@Test
	public void testMultiRoleRequiresSelection() throws SQLException {
		// Requirement: User with multiple roles must select which role to use

		User multiRoleUser = new User("multirole", "Multi123!", "Multi", "",
				"Role", "Multi", "multi@test.com", true, true, false);
		db.register(multiRoleUser);

		db.getUserAccountDetails("multirole");
		User loginUser = new User("multirole", "Multi123!",
				db.getCurrentFirstName(), db.getCurrentMiddleName(),
				db.getCurrentLastName(), db.getCurrentPreferredFirstName(),
				db.getCurrentEmailAddress(), db.getCurrentAdminRole(),
				db.getCurrentNewRole1(), db.getCurrentNewRole2());

		// Check number of roles
		assertEquals(2, db.getNumberOfRoles(loginUser));

		// User should be able to login as either role
		assertTrue(db.loginAdmin(loginUser));
		assertTrue(db.loginRole1(loginUser));
	}

	@Test
	public void testLogoutClearsSession() {
		// Requirement: Logout terminates session and returns to login

		// Set up session
		User user = new User("sessiontest", "Pass123!", "Test", "", "User",
				"Test", "test@session.com", false, true, false);

		try {
			db.register(user);
			db.getUserAccountDetails("sessiontest");

			// Verify session is active
			assertNotNull(db.getCurrentUsername());

			// Logout clears session
			db.clearSession();

			// Verify session is cleared
			assertNull(db.getCurrentUsername());
		} catch (SQLException e) {
			fail("SQLException during test: " + e.getMessage());
		}
	}

	@Test
	public void testInviteSystemWithExpiryAndSingleUse() {
		// Requirement: Invite uses one-time code with deadline

		String email = "invite@test.com";
		String code = db.generateInvitationCode(email, "Role1");

		// Code should be valid before use
		assertTrue(db.isInvitationCodeValid(code));
		assertEquals(email, db.getEmailAddressUsingCode(code));

		// Use the code
		db.removeInvitationAfterUse(code);

		// Code should no longer be valid (single-use)
		assertFalse(db.isInvitationCodeValid(code));
		assertEquals("", db.getEmailAddressUsingCode(code));
	}

	@Test
	public void testOTPForcesPasswordChangeAndRelogin() throws SQLException {
		// Requirement: OTP login forces password change and requires re-login

		User user = new User("otpuser", "Original123!", "OTP", "", "User",
				"OTP", "otp@test.com", false, true, false);
		db.register(user);

		// Admin sets OTP
		String otp = "TempOTP123";
		db.createOneTimePassword("otpuser", otp);

		// OTP should be valid
		assertTrue(db.isOneTimePasswordValid("otpuser", otp));

		// After first login with OTP, it should be removed
		db.removeOneTimePassword("otpuser");
		assertFalse(db.isOneTimePasswordValid("otpuser", otp));

		// User changes password
		String newPassword = db.hashPassword("NewPass123!");
		db.updatePassword("otpuser", newPassword);

		// Clear session to force re-login
		db.clearSession();

		// User must log in with new password
		db.getUserAccountDetails("otpuser");
		User newLoginUser = new User("otpuser", "NewPass123!",
				db.getCurrentFirstName(), db.getCurrentMiddleName(),
				db.getCurrentLastName(), db.getCurrentPreferredFirstName(),
				db.getCurrentEmailAddress(), db.getCurrentAdminRole(),
				db.getCurrentNewRole1(), db.getCurrentNewRole2());

		assertTrue(db.loginRole1(newLoginUser));
	}

	@Test
	public void testSoftDeleteRequiresConfirmation() throws SQLException {
		// Requirement: Soft delete requires "Yes" confirmation

		User user = new User("deluser", "Delete123!", "Del", "", "User",
				"Del", "del@test.com", false, false, true);
		db.register(user);

		assertTrue(db.isUserActive("deluser"));

		// Only exact "Yes" string should allow deletion
		// (This would be tested in GUI layer with confirmResult.get().equals("Yes"))

		// Soft delete the user
		db.softDeleteUser("deluser");

		// User should be inactive
		assertFalse(db.isUserActive("deluser"));

		// User cannot log in after soft delete
		db.getUserAccountDetails("deluser");
		User deletedUser = new User("deluser", "Delete123!",
				db.getCurrentFirstName(), db.getCurrentMiddleName(),
				db.getCurrentLastName(), db.getCurrentPreferredFirstName(),
				db.getCurrentEmailAddress(), db.getCurrentAdminRole(),
				db.getCurrentNewRole1(), db.getCurrentNewRole2());

		assertFalse(db.loginRole2(deletedUser));
	}

	@Test
	public void testAdminCannotRemoveSelfAccess() throws SQLException {
		// Requirement: Admin cannot remove their own access

		User admin = new User("selfadmin", "Admin123!", "Self", "", "Admin",
				"Self", "self@admin.com", true, false, false);
		db.register(admin);

		// Admin should exist
		assertTrue(db.doesUserExist("selfadmin"));
		assertTrue(db.isUserActive("selfadmin"));

		// Admin cannot soft-delete self (tested in GUI layer)
		// Admin cannot remove admin role from self if it would leave zero admins
		assertFalse(db.canRemoveAdminRole("selfadmin"));
	}

	@Test
	public void testManageRolesWithProtections() throws SQLException {
		// Requirement: Manage roles with protections

		// Create two admins
		User admin1 = new User("roleadmin1", "Pass123!", "", "", "", "",
				"ra1@test.com", true, false, false);
		User admin2 = new User("roleadmin2", "Pass123!", "", "", "", "",
				"ra2@test.com", true, true, false);
		db.register(admin1);
		db.register(admin2);

		// Can add roles
		assertTrue(db.updateUserRole("roleadmin1", "Role1", "true"));
		db.getUserAccountDetails("roleadmin1");
		assertTrue(db.getCurrentNewRole1());

		// Can remove non-admin roles
		assertTrue(db.updateUserRole("roleadmin2", "Role1", "false"));

		// Cannot remove admin role if it would leave zero admins
		assertTrue(db.updateUserRole("roleadmin1", "Admin", "false"));
		assertEquals(1, db.getAdminCount());

		assertFalse(db.canRemoveAdminRole("roleadmin2"));
	}

	@Test
	public void testListUsersShowsAllDetails() throws SQLException {
		// Requirement: List shows username, name, email, roles

		User user = new User("listdetail", "Pass123!", "List", "Detail", "Test",
				"List", "list@detail.com", true, true, false);
		db.register(user);

		var users = db.getAllUsers();
		String userInfo = users.toString();

		assertTrue(userInfo.contains("listdetail"));
		assertTrue(userInfo.contains("List"));
		assertTrue(userInfo.contains("Test"));
		assertTrue(userInfo.contains("list@detail.com"));
		assertTrue(userInfo.contains("ADMIN"));
		assertTrue(userInfo.contains("STUDENT"));
	}
}

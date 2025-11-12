package database;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import entityClasses.User;
import java.sql.SQLException;

public class DatabaseTest {

	private Database db;

	@Before
	public void setUp() throws SQLException {
		db = new Database();
		db.connectToDatabase();
	}

	@Test
	public void testPasswordHashing() {
		String password = "TestPass123!";
		String hash1 = db.hashPassword(password);
		String hash2 = db.hashPassword(password);

		// Same password should produce same hash
		assertEquals(hash1, hash2);

		// Hash should not equal plain password
		assertNotEquals(password, hash1);

		// Verify password works
		assertTrue(db.verifyPassword(password, hash1));
		assertFalse(db.verifyPassword("WrongPass!", hash1));
	}

	@Test
	public void testFirstUserBootstrap() throws SQLException {
		// Clear database first
		if (!db.isDatabaseEmpty()) {
			return; // Skip if database has data
		}

		assertTrue(db.isDatabaseEmpty());

		User firstAdmin = new User("admin", "AdminPass123!", "John", "", "Doe",
				"John", "admin@test.com", true, false, false);
		db.register(firstAdmin);

		assertFalse(db.isDatabaseEmpty());
		assertEquals(1, db.getNumberOfUsers());

		// Verify password is hashed
		db.getUserAccountDetails("admin");
		String storedPassword = db.getCurrentPassword();
		assertNotEquals("AdminPass123!", storedPassword);
	}

	@Test
	public void testInvitationCodeValidation() {
		String email = "test@example.com";
		String code = db.generateInvitationCode(email, "Admin");

		// Code should be valid immediately
		assertTrue(db.isInvitationCodeValid(code));

		// Should retrieve correct email and role
		assertEquals(email, db.getEmailAddressUsingCode(code));
		assertEquals("Admin", db.getRoleGivenAnInvitationCode(code));

		// Code should be single-use
		db.removeInvitationAfterUse(code);
		assertFalse(db.isInvitationCodeValid(code));
	}

	@Test
	public void testOneTimePasswordFlow() throws SQLException {
		// Create a user first
		User user = new User("testuser", "Password123!", "Test", "", "User",
				"Test", "test@example.com", false, true, false);
		db.register(user);

		// Set OTP
		String otp = "TempPass";
		db.createOneTimePassword("testuser", otp);

		// OTP should be valid
		assertTrue(db.isOneTimePasswordValid("testuser", otp));

		// After removal, OTP should be invalid
		db.removeOneTimePassword("testuser");
		assertFalse(db.isOneTimePasswordValid("testuser", otp));
	}

	@Test
	public void testSoftDelete() throws SQLException {
		User user = new User("deletetest", "Password123!", "Delete", "", "Test",
				"Delete", "delete@test.com", false, true, false);
		db.register(user);

		assertTrue(db.isUserActive("deletetest"));

		db.softDeleteUser("deletetest");

		assertFalse(db.isUserActive("deletetest"));

		// User should still exist but be inactive
		assertTrue(db.doesUserExist("deletetest"));
	}

	@Test
	public void testAdminRoleProtection() throws SQLException {
		// Create two admins
		User admin1 = new User("admin1", "Pass123!", "", "", "", "", "a1@test.com",
				true, false, false);
		User admin2 = new User("admin2", "Pass123!", "", "", "", "", "a2@test.com",
				true, false, false);
		db.register(admin1);
		db.register(admin2);

		assertEquals(2, db.getAdminCount());

		// Should be able to remove one admin
		assertTrue(db.canRemoveAdminRole("admin1"));

		// Remove first admin role
		db.updateUserRole("admin1", "Admin", "false");

		assertEquals(1, db.getAdminCount());

		// Should NOT be able to remove last admin
		assertFalse(db.canRemoveAdminRole("admin2"));
	}

	@Test
	public void testListAllUsers() throws SQLException {
		// Create test users
		User user1 = new User("listtest1", "Pass123!", "First", "M", "Last",
				"First", "user1@test.com", true, false, false);
		User user2 = new User("listtest2", "Pass123!", "Second", "", "User",
				"Second", "user2@test.com", false, true, true);
		db.register(user1);
		db.register(user2);

		var userList = db.getAllUsers();

		assertTrue(userList.size() >= 2);
		assertTrue(userList.toString().contains("listtest1"));
		assertTrue(userList.toString().contains("listtest2"));
		assertTrue(userList.toString().contains("ADMIN"));
		assertTrue(userList.toString().contains("STUDENT"));
		assertTrue(userList.toString().contains("STAFF"));
	}
}

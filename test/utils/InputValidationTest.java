package utils;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * <p>Title: InputValidationTest - JUnit Test Class</p>
 *
 * <p>Description: Comprehensive test suite for InputValidation helper methods.
 * Tests all validation rules for email, password, name, and username inputs.</p>
 *
 * <p>Copyright: Team Project © 2025</p>
 *
 * @author CSE360 Team
 * @version 1.00 2025-01-10
 */
public class InputValidationTest {

	// ==================== EMAIL VALIDATION TESTS ====================

	@Test
	public void testValidEmail() {
		assertTrue("Valid email should pass", InputValidation.isValidEmail("user@example.com"));
		assertTrue("Valid email with subdomain", InputValidation.isValidEmail("user@mail.example.com"));
		assertTrue("Valid email with numbers", InputValidation.isValidEmail("user123@example.com"));
		assertTrue("Valid email with dots", InputValidation.isValidEmail("first.last@example.com"));
		assertTrue("Valid email with plus", InputValidation.isValidEmail("user+tag@example.com"));
	}

	@Test
	public void testInvalidEmail() {
		assertFalse("Email without @", InputValidation.isValidEmail("userexample.com"));
		assertFalse("Email without domain", InputValidation.isValidEmail("user@"));
		assertFalse("Email without TLD", InputValidation.isValidEmail("user@example"));
		assertFalse("Empty email", InputValidation.isValidEmail(""));
		assertFalse("Null email", InputValidation.isValidEmail(null));
		assertFalse("Email with spaces", InputValidation.isValidEmail("user @example.com"));
	}

	@Test
	public void testValidateEmailMessage() {
		assertEquals("Valid email returns empty string", "", InputValidation.validateEmail("user@example.com"));
		assertTrue("Invalid email returns error message",
			InputValidation.validateEmail("invalid").contains("Invalid email format"));
		assertTrue("Empty email returns error message",
			InputValidation.validateEmail("").contains("cannot be empty"));
	}

	// ==================== NAME VALIDATION TESTS ====================

	@Test
	public void testValidName() {
		assertTrue("Single name", InputValidation.isValidName("John"));
		assertTrue("Name with space", InputValidation.isValidName("Mary Jane"));
		assertTrue("Name with hyphen", InputValidation.isValidName("Anne-Marie"));
		assertTrue("Name with apostrophe", InputValidation.isValidName("O'Brien"));
		assertTrue("Mixed case name", InputValidation.isValidName("McDonald"));
	}

	@Test
	public void testInvalidName() {
		assertFalse("Name with numbers", InputValidation.isValidName("John123"));
		assertFalse("Name with special chars", InputValidation.isValidName("John@Doe"));
		assertFalse("Empty name", InputValidation.isValidName(""));
		assertFalse("Null name", InputValidation.isValidName(null));
		assertFalse("Name with underscore", InputValidation.isValidName("John_Doe"));
	}

	@Test
	public void testValidateNameMessage() {
		assertEquals("Valid name returns empty string",
			"", InputValidation.validateName("John", "First Name"));
		assertTrue("Invalid name returns error with field name",
			InputValidation.validateName("John123", "First Name").contains("First Name"));
		assertTrue("Empty name returns error",
			InputValidation.validateName("", "Last Name").contains("cannot be empty"));
	}

	// ==================== PASSWORD VALIDATION TESTS ====================

	@Test
	public void testValidPassword() {
		assertEquals("Valid strong password", "", InputValidation.validatePassword("Password123!"));
		assertEquals("Password with all requirements", "", InputValidation.validatePassword("Abcd1234!@#$"));
		assertEquals("Minimum length password", "", InputValidation.validatePassword("Pass123!"));
	}

	@Test
	public void testPasswordTooShort() {
		String result = InputValidation.validatePassword("Pass1!");
		assertTrue("Too short password", result.contains("at least 8 characters"));
	}

	@Test
	public void testPasswordTooLong() {
		String longPassword = "A".repeat(33) + "1!";
		String result = InputValidation.validatePassword(longPassword);
		assertTrue("Too long password", result.contains("not exceed 32 characters"));
	}

	@Test
	public void testPasswordMissingUppercase() {
		String result = InputValidation.validatePassword("password123!");
		assertTrue("Missing uppercase", result.contains("uppercase letter"));
	}

	@Test
	public void testPasswordMissingLowercase() {
		String result = InputValidation.validatePassword("PASSWORD123!");
		assertTrue("Missing lowercase", result.contains("lowercase letter"));
	}

	@Test
	public void testPasswordMissingDigit() {
		String result = InputValidation.validatePassword("Password!");
		assertTrue("Missing digit", result.contains("digit"));
	}

	@Test
	public void testPasswordMissingSpecialChar() {
		String result = InputValidation.validatePassword("Password123");
		assertTrue("Missing special char", result.contains("special character"));
	}

	@Test
	public void testPasswordEmpty() {
		String result = InputValidation.validatePassword("");
		assertTrue("Empty password", result.contains("cannot be empty"));
	}

	// ==================== PASSWORD MATCH TESTS ====================

	@Test
	public void testPasswordsMatch() {
		assertTrue("Identical passwords", InputValidation.passwordsMatch("Password123!", "Password123!"));
		assertFalse("Different passwords", InputValidation.passwordsMatch("Password123!", "Password124!"));
		assertFalse("Null password", InputValidation.passwordsMatch(null, "Password123!"));
		assertFalse("Both null", InputValidation.passwordsMatch(null, null));
	}

	// ==================== USERNAME VALIDATION TESTS ====================

	@Test
	public void testValidUsername() {
		assertEquals("Valid username", "", InputValidation.validateUsername("john_doe"));
		assertEquals("Username with numbers", "", InputValidation.validateUsername("user123"));
		assertEquals("Username with hyphen", "", InputValidation.validateUsername("john-doe"));
		assertEquals("Username with underscore", "", InputValidation.validateUsername("john_doe_123"));
	}

	@Test
	public void testUsernameTooShort() {
		String result = InputValidation.validateUsername("ab");
		assertTrue("Too short username", result.contains("at least 3 characters"));
	}

	@Test
	public void testUsernameTooLong() {
		String result = InputValidation.validateUsername("a".repeat(21));
		assertTrue("Too long username", result.contains("not exceed 20 characters"));
	}

	@Test
	public void testUsernameInvalidChars() {
		String result = InputValidation.validateUsername("user@name");
		assertTrue("Invalid characters", result.contains("letters, numbers, underscores, and hyphens"));
	}

	@Test
	public void testUsernameEmpty() {
		String result = InputValidation.validateUsername("");
		assertTrue("Empty username", result.contains("cannot be empty"));
	}

	// ==================== NOT EMPTY VALIDATION TESTS ====================

	@Test
	public void testValidateNotEmpty() {
		assertEquals("Non-empty field", "", InputValidation.validateNotEmpty("value", "Field"));
		assertTrue("Empty field", InputValidation.validateNotEmpty("", "Field").contains("cannot be empty"));
		assertTrue("Null field", InputValidation.validateNotEmpty(null, "Field").contains("cannot be empty"));
		assertTrue("Whitespace only", InputValidation.validateNotEmpty("   ", "Field").contains("cannot be empty"));
	}

	// ==================== SANITIZE TESTS ====================

	@Test
	public void testSanitize() {
		assertEquals("Trim whitespace", "value", InputValidation.sanitize("  value  "));
		assertEquals("Null input", "", InputValidation.sanitize(null));
		assertEquals("Empty input", "", InputValidation.sanitize(""));
		assertEquals("No change needed", "value", InputValidation.sanitize("value"));
	}

	// ==================== EDGE CASES ====================

	@Test
	public void testEmailWithMultipleDots() {
		assertTrue("Email with dots in local part",
			InputValidation.isValidEmail("first.middle.last@example.com"));
		assertTrue("Email with dots in domain",
			InputValidation.isValidEmail("user@mail.sub.example.com"));
	}

	@Test
	public void testNameWithMultipleSpaces() {
		assertTrue("Name with multiple parts",
			InputValidation.isValidName("Mary Anne Jane Smith"));
	}

	@Test
	public void testPasswordBoundaryLength() {
		assertEquals("Exactly 8 chars valid", "",
			InputValidation.validatePassword("Pass123!"));
		assertEquals("Exactly 32 chars valid", "",
			InputValidation.validatePassword("A".repeat(26) + "bcde12!@"));
	}

	@Test
	public void testUsernameMinMaxLength() {
		assertEquals("Exactly 3 chars", "", InputValidation.validateUsername("abc"));
		assertEquals("Exactly 20 chars", "", InputValidation.validateUsername("a".repeat(20)));
	}

	// ==================== SPECIAL CHARACTERS IN PASSWORD ====================

	@Test
	public void testPasswordAllSpecialChars() {
		String[] specialChars = {"~", "`", "!", "@", "#", "$", "%", "^", "&", "*",
			"(", ")", "_", "-", "+", "=", "{", "}", "[", "]", "|", "\\", ":", ";",
			"\"", "'", "<", ">", ",", ".", "?", "/"};

		for (String special : specialChars) {
			String password = "Password1" + special;
			assertEquals("Password with " + special, "", InputValidation.validatePassword(password));
		}
	}
}

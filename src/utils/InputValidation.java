package utils;

import java.util.regex.Pattern;

/**
 * <p>Title: InputValidation - Utility Class for Input Validation</p>
 *
 * <p>Description: This class provides centralized validation helper methods
 * for all user input validation across the application. All methods are static
 * and reusable to ensure consistent validation rules.</p>
 *
 * <p>Copyright: Team Project © 2025</p>
 *
 * @author CSE360 Team
 * @version 1.00 2025-01-10 Initial implementation with comprehensive validation
 */
public class InputValidation {

	// Email validation pattern (RFC 5322 simplified)
	private static final Pattern EMAIL_PATTERN = Pattern.compile(
		"^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
	);

	// Name validation pattern (letters, spaces, hyphens, apostrophes only)
	private static final Pattern NAME_PATTERN = Pattern.compile(
		"^[a-zA-Z]+(?:[\\s'-][a-zA-Z]+)*$"
	);

	/**
	 * Validates email address format
	 *
	 * @param email The email address to validate
	 * @return true if email is valid, false otherwise
	 */
	public static boolean isValidEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			return false;
		}
		return EMAIL_PATTERN.matcher(email.trim()).matches();
	}

	/**
	 * Validates email and returns error message if invalid
	 *
	 * @param email The email address to validate
	 * @return Empty string if valid, error message if invalid
	 */
	public static String validateEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			return "Email address cannot be empty";
		}
		if (!isValidEmail(email)) {
			return "Invalid email format. Expected: user@domain.com";
		}
		return "";
	}

	/**
	 * Validates that name contains only letters (and spaces, hyphens, apostrophes)
	 *
	 * @param name The name to validate
	 * @return true if name is valid, false otherwise
	 */
	public static boolean isValidName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return false;
		}
		return NAME_PATTERN.matcher(name.trim()).matches();
	}

	/**
	 * Validates name and returns error message if invalid
	 *
	 * @param name The name to validate
	 * @param fieldName The field name for error message (e.g., "First Name")
	 * @return Empty string if valid, error message if invalid
	 */
	public static String validateName(String name, String fieldName) {
		if (name == null || name.trim().isEmpty()) {
			return fieldName + " cannot be empty";
		}
		if (!isValidName(name)) {
			return fieldName + " must contain only letters (no digits or symbols)";
		}
		return "";
	}

	/**
	 * Validates that two passwords match
	 *
	 * @param password1 First password
	 * @param password2 Second password (confirmation)
	 * @return true if passwords match, false otherwise
	 */
	public static boolean passwordsMatch(String password1, String password2) {
		if (password1 == null || password2 == null) {
			return false;
		}
		return password1.equals(password2);
	}

	/**
	 * Validates password strength
	 *
	 * @param password The password to validate
	 * @return Empty string if valid, error message if invalid
	 */
	public static String validatePassword(String password) {
		if (password == null || password.isEmpty()) {
			return "Password cannot be empty";
		}

		if (password.length() < 8) {
			return "Password must be at least 8 characters long";
		}

		if (password.length() > 32) {
			return "Password must not exceed 32 characters";
		}

		boolean hasUpper = false;
		boolean hasLower = false;
		boolean hasDigit = false;
		boolean hasSpecial = false;

		for (char c : password.toCharArray()) {
			if (Character.isUpperCase(c)) hasUpper = true;
			else if (Character.isLowerCase(c)) hasLower = true;
			else if (Character.isDigit(c)) hasDigit = true;
			else if ("~`!@#$%^&*()_-+={}[]|\\:;\"'<>,.?/".indexOf(c) >= 0) hasSpecial = true;
		}

		if (!hasUpper) return "Password must contain at least one uppercase letter";
		if (!hasLower) return "Password must contain at least one lowercase letter";
		if (!hasDigit) return "Password must contain at least one digit";
		if (!hasSpecial) return "Password must contain at least one special character (~`!@#$%^&*()_-+={}[]|\\:;\"'<>,.?/)";

		return "";
	}

	/**
	 * Validates username format
	 *
	 * @param username The username to validate
	 * @return Empty string if valid, error message if invalid
	 */
	public static String validateUsername(String username) {
		if (username == null || username.trim().isEmpty()) {
			return "Username cannot be empty";
		}

		String trimmed = username.trim();

		if (trimmed.length() < 3) {
			return "Username must be at least 3 characters long";
		}

		if (trimmed.length() > 20) {
			return "Username must not exceed 20 characters";
		}

		// Username can contain letters, numbers, underscores, and hyphens
		if (!trimmed.matches("^[a-zA-Z0-9_-]+$")) {
			return "Username can only contain letters, numbers, underscores, and hyphens";
		}

		return "";
	}

	/**
	 * Validates that a field is not empty
	 *
	 * @param value The value to check
	 * @param fieldName The field name for error message
	 * @return Empty string if valid, error message if invalid
	 */
	public static String validateNotEmpty(String value, String fieldName) {
		if (value == null || value.trim().isEmpty()) {
			return fieldName + " cannot be empty";
		}
		return "";
	}

	/**
	 * Sanitizes input by trimming whitespace
	 *
	 * @param input The input to sanitize
	 * @return Trimmed input, or empty string if null
	 */
	public static String sanitize(String input) {
		return input == null ? "" : input.trim();
	}
}

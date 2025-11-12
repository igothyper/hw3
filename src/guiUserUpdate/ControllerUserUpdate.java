package guiUserUpdate;

import database.Database;
import entityClasses.User;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import utils.InputValidation;

public class ControllerUserUpdate {
	/*-********************************************************************************************

	The Controller for ViewUserUpdate

	**********************************************************************************************/

	/**********
	 * <p> Title: ControllerUserUpdate Class</p>
	 *
	 * <p> Description: This static class supports the actions initiated by the ViewUserUpdate
	 * class. Includes validation for all user inputs.</p>
	 *
	 */

	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/*-********************************************************************************************

	The User Interface Actions for this page

	**********************************************************************************************/


	/**********
	 * <p> Method: public goToUserHomePage(Stage theStage, User theUser) </p>
	 *
	 * <p> Description: This method is called when the user has clicked on the button to
	 * proceed to the user's home page.
	 *
	 * @param theStage specifies the JavaFX Stage for next next GUI page and it's methods
	 *
	 * @param theUser specifies the user so we go to the right page and so the right information
	 */
	protected static void goToUserHomePage(Stage theStage, User theUser) {

		// Get the roles the user selected during login
		int theRole = applicationMain.FoundationsMain.activeHomePage;

		// Use that role to proceed to that role's home page
		switch (theRole) {
		case 1:
			guiAdminHome.ViewAdminHome.displayAdminHome(theStage, theUser);
			break;
		case 2:
			guiRole1.ViewRole1Home.displayRole1Home(theStage, theUser);
			break;
		case 3:
			guiRole2.ViewRole2Home.displayRole2Home(theStage, theUser);
			break;
		default:
			System.out.println("*** ERROR *** UserUpdate goToUserHome has an invalid role: " +
					theRole);
			System.exit(0);
		}
 	}

	/**
	 * Update password with validation
	 */
	protected static void updatePassword(Stage theStage, User theUser) {
		// Create password change dialog
		TextInputDialog passwordDialog1 = new TextInputDialog("");
		passwordDialog1.setTitle("Update Password");
		passwordDialog1.setHeaderText("Enter New Password");
		passwordDialog1.setContentText("New Password:");

		var result1 = passwordDialog1.showAndWait();
		if (!result1.isPresent() || result1.get().trim().isEmpty()) {
			return;
		}

		String newPassword1 = result1.get();

		// Validate password
		String passwordError = InputValidation.validatePassword(newPassword1);
		if (!passwordError.isEmpty()) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Invalid Password");
			alert.setHeaderText("Password Validation Failed");
			alert.setContentText(passwordError);
			alert.showAndWait();
			return;
		}

		// Confirm password
		TextInputDialog passwordDialog2 = new TextInputDialog("");
		passwordDialog2.setTitle("Confirm Password");
		passwordDialog2.setHeaderText("Confirm New Password");
		passwordDialog2.setContentText("Confirm Password:");

		var result2 = passwordDialog2.showAndWait();
		if (!result2.isPresent()) {
			return;
		}

		String newPassword2 = result2.get();

		// Check passwords match
		if (!InputValidation.passwordsMatch(newPassword1, newPassword2)) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Password Mismatch");
			alert.setHeaderText("Passwords Don't Match");
			alert.setContentText("The two passwords must match. Please try again.");
			alert.showAndWait();
			return;
		}

		// Hash and update password
		String hashedPassword = theDatabase.hashPassword(newPassword1);
		theDatabase.updatePassword(theUser.getUserName(), hashedPassword);
		theUser.setPassword(hashedPassword);

		Alert success = new Alert(Alert.AlertType.INFORMATION);
		success.setTitle("Success");
		success.setHeaderText("Password Updated");
		success.setContentText("Your password has been updated successfully.");
		success.showAndWait();
	}

	/**
	 * Validate and update first name
	 */
	protected static boolean validateAndUpdateFirstName(String newName) {
		String error = InputValidation.validateName(newName, "First Name");
		if (!error.isEmpty()) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Invalid Input");
			alert.setHeaderText("First Name Validation Failed");
			alert.setContentText(error);
			alert.showAndWait();
			return false;
		}
		return true;
	}

	/**
	 * Validate and update last name
	 */
	protected static boolean validateAndUpdateLastName(String newName) {
		String error = InputValidation.validateName(newName, "Last Name");
		if (!error.isEmpty()) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Invalid Input");
			alert.setHeaderText("Last Name Validation Failed");
			alert.setContentText(error);
			alert.showAndWait();
			return false;
		}
		return true;
	}

	/**
	 * Validate and update email
	 */
	protected static boolean validateAndUpdateEmail(String newEmail) {
		String error = InputValidation.validateEmail(newEmail);
		if (!error.isEmpty()) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Invalid Input");
			alert.setHeaderText("Email Validation Failed");
			alert.setContentText(error);
			alert.showAndWait();
			return false;
		}
		return true;
	}
}

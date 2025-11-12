package guiPasswordChange;

import database.Database;
import javafx.stage.Stage;

public class ControllerPasswordChange {

	private static Database theDatabase = applicationMain.FoundationsMain.database;

	protected static void clearError() {
		ViewPasswordChange.label_ErrorMessage.setText("");
	}

	protected static void doChangePassword(Stage theStage) {
		String newPassword1 = ViewPasswordChange.text_NewPassword1.getText();
		String newPassword2 = ViewPasswordChange.text_NewPassword2.getText();

		// Check passwords match
		if (!newPassword1.equals(newPassword2)) {
			ViewPasswordChange.text_NewPassword1.setText("");
			ViewPasswordChange.text_NewPassword2.setText("");
			ViewPasswordChange.label_ErrorMessage.setText("The two passwords must match. Please try again!");
			return;
		}

		// Validate password using FSM
		String passwordError = passwordPopUpWindow.Model.evaluatePassword(newPassword1);
		if (!passwordError.isEmpty()) {
			ViewPasswordChange.text_NewPassword1.setText("");
			ViewPasswordChange.text_NewPassword2.setText("");
			ViewPasswordChange.label_ErrorMessage.setText("Password does not meet requirements: " + passwordError);
			return;
		}

		// Update password in database
		String hashedPassword = theDatabase.hashPassword(newPassword1);
		theDatabase.updatePassword(ViewPasswordChange.username, hashedPassword);

		// Clear session and force re-login
		theDatabase.clearSession();

		// Show success message and navigate to login
		javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
		alert.setTitle("Password Changed");
		alert.setHeaderText("Success");
		alert.setContentText("Your password has been changed successfully. Please log in again.");
		alert.showAndWait();

		guiUserLogin.ViewUserLogin.displayUserLogin(theStage);
	}
}

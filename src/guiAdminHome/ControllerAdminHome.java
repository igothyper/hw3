package guiAdminHome;

import database.Database;

/*******
 * <p> Title: GUIAdminHomePage Class. </p>
 * 
 * <p> Description: The Java/FX-based Admin Home Page.  This class provides the controller actions
 * basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page contains a number of buttons that have not yet been implemented.  WHen those buttons
 * are pressed, an alert pops up to tell the user that the function associated with the button has
 * not been implemented. Also, be aware that What has been implemented may not work the way the
 * final product requires and there maybe defects in this code.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-08-17 Initial version
 *  
 */

public class ControllerAdminHome {
	
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	*/

	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/**********
	 * <p> 
	 * 
	 * Title: performInvitation () Method. </p>
	 * 
	 * <p> Description: Protected method to send an email inviting a potential user to establish
	 * an account and a specific role. </p>
	 */
	protected static void performInvitation () {
		// Verify that the email address is valid - If not alert the user and return
		String emailAddress = ViewAdminHome.text_InvitationEmailAddress.getText();
		if (invalidEmailAddress(emailAddress)) {
			return;
		}
		
		// Check to ensure that we are not sending a second message with a new invitation code to
		// the same email address.  
		if (theDatabase.emailaddressHasBeenUsed(emailAddress)) {
			ViewAdminHome.alertEmailError.setContentText(
					"An invitation has already been sent to this email address.");
			ViewAdminHome.alertEmailError.showAndWait();
			return;
		}
		
		// Inform the user that the invitation has been sent and display the invitation code
		String theSelectedRole = (String) ViewAdminHome.combobox_SelectRole.getValue();
		String invitationCode = theDatabase.generateInvitationCode(emailAddress,
				theSelectedRole);
		String msg = "Code: " + invitationCode + " for role " + theSelectedRole + 
				" was sent to: " + emailAddress;
		System.out.println(msg);
		ViewAdminHome.alertEmailSent.setContentText(msg);
		ViewAdminHome.alertEmailSent.showAndWait();
		
		// Update the Admin Home pages status
		ViewAdminHome.text_InvitationEmailAddress.setText("");
		ViewAdminHome.label_NumberOfInvitations.setText("Number of outstanding invitations: " + 
				theDatabase.getNumberOfInvitations());
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: manageInvitations () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
	protected static void manageInvitations () {
		System.out.println("\n*** WARNING ***: Manage Invitations Not Yet Implemented");
		ViewAdminHome.alertNotImplemented.setTitle("*** WARNING ***");
		ViewAdminHome.alertNotImplemented.setHeaderText("Manage Invitations Issue");
		ViewAdminHome.alertNotImplemented.setContentText("Manage Invitations Not Yet Implemented");
		ViewAdminHome.alertNotImplemented.showAndWait();
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: setOnetimePassword () Method. </p>
	 * 
	 * <p> Description: Protected method that creates a one-time password for a user. </p>
	 */
	protected static void setOnetimePassword () {
		// Create a simple dialog to get username
		javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
		dialog.setTitle("Set One-Time Password");
		dialog.setHeaderText("Enter username for one-time password");
		dialog.setContentText("Username:");
		
		java.util.Optional<String> result = dialog.showAndWait();
		if (result.isPresent() && !result.get().trim().isEmpty()) {
			String username = result.get().trim();
			
			// Check if user exists and is active
			if (!theDatabase.doesUserExist(username) || !theDatabase.isUserActive(username)) {
				ViewAdminHome.alertNotImplemented.setTitle("Error");
				ViewAdminHome.alertNotImplemented.setHeaderText("User Not Found");
				ViewAdminHome.alertNotImplemented.setContentText("User does not exist or is inactive.");
				ViewAdminHome.alertNotImplemented.showAndWait();
				return;
			}
			
			// Generate OTP
			String otp = java.util.UUID.randomUUID().toString().substring(0, 8);
			theDatabase.createOneTimePassword(username, otp);
			
			ViewAdminHome.alertNotImplemented.setTitle("One-Time Password Created");
			ViewAdminHome.alertNotImplemented.setHeaderText("OTP Generated");
			ViewAdminHome.alertNotImplemented.setContentText("One-time password for " + username + ": " + otp + "\n(Valid for 24 hours)");
			ViewAdminHome.alertNotImplemented.showAndWait();
		}
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: deleteUser () Method. </p>
	 * 
	 * <p> Description: Protected method that soft deletes a user with confirmation. </p>
	 */
	protected static void deleteUser() {
		// Create a simple dialog to get username
		javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
		dialog.setTitle("Delete User");
		dialog.setHeaderText("Enter username to delete");
		dialog.setContentText("Username:");
		
		java.util.Optional<String> result = dialog.showAndWait();
		if (result.isPresent() && !result.get().trim().isEmpty()) {
			String username = result.get().trim();
			
			// Check if user exists and is active
			if (!theDatabase.doesUserExist(username) || !theDatabase.isUserActive(username)) {
				ViewAdminHome.alertNotImplemented.setTitle("Error");
				ViewAdminHome.alertNotImplemented.setHeaderText("User Not Found");
				ViewAdminHome.alertNotImplemented.setContentText("User does not exist or is already inactive.");
				ViewAdminHome.alertNotImplemented.showAndWait();
				return;
			}
			
			// Check if trying to delete self
			if (username.equals(ViewAdminHome.theUser.getUserName())) {
				ViewAdminHome.alertNotImplemented.setTitle("Error");
				ViewAdminHome.alertNotImplemented.setHeaderText("Cannot Delete Self");
				ViewAdminHome.alertNotImplemented.setContentText("You cannot delete your own account.");
				ViewAdminHome.alertNotImplemented.showAndWait();
				return;
			}
			
			// Confirmation dialog
			javafx.scene.control.Alert confirmDialog = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
			confirmDialog.setTitle("Confirm Deletion");
			confirmDialog.setHeaderText("Are you sure you want to delete user: " + username + "?");
			confirmDialog.setContentText("Type 'Yes' to confirm deletion:");
			
			javafx.scene.control.TextInputDialog confirmInput = new javafx.scene.control.TextInputDialog();
			confirmInput.setTitle("Confirm Deletion");
			confirmInput.setHeaderText("Type 'Yes' to confirm deletion of user: " + username);
			confirmInput.setContentText("Confirmation:");
			
			java.util.Optional<String> confirmResult = confirmInput.showAndWait();
			if (confirmResult.isPresent() && confirmResult.get().equals("Yes")) {
				theDatabase.softDeleteUser(username);
				ViewAdminHome.alertNotImplemented.setTitle("Success");
				ViewAdminHome.alertNotImplemented.setHeaderText("User Deleted");
				ViewAdminHome.alertNotImplemented.setContentText("User " + username + " has been deactivated.");
				ViewAdminHome.alertNotImplemented.showAndWait();
			}
		}
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: listUsers () Method. </p>
	 * 
	 * <p> Description: Protected method that lists all users with their details. </p>
	 */
	protected static void listUsers() {
		java.util.List<String> users = theDatabase.getAllUsers();
		StringBuilder userList = new StringBuilder();
		userList.append("All Active Users:\n\n");
		
		if (users.isEmpty()) {
			userList.append("No active users found.");
		} else {
			for (String user : users) {
				userList.append(user).append("\n");
			}
		}
		
		ViewAdminHome.alertNotImplemented.setTitle("User List");
		ViewAdminHome.alertNotImplemented.setHeaderText("Active Users");
		ViewAdminHome.alertNotImplemented.setContentText(userList.toString());
		ViewAdminHome.alertNotImplemented.showAndWait();
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: addRemoveRoles () Method. </p>
	 * 
	 * <p> Description: Protected method that allows an admin to add and remove roles for any of
	 * the users currently in the system.  This is done by invoking the AddRemoveRoles Page. There
	 * is no need to specify the home page for the return as this can only be initiated by and
	 * Admin.</p>
	 */
	protected static void addRemoveRoles() {
		guiAddRemoveRoles.ViewAddRemoveRoles.displayAddRemoveRoles(ViewAdminHome.theStage, 
				ViewAdminHome.theUser);
	}
	
	/**********
	 * <p>
	 *
	 * Title: invalidEmailAddress () Method. </p>
	 *
	 * <p> Description: Protected method that checks an email address before it is
	 * used to reduce errors. Uses InputValidation helper for proper email format validation.</p>
	 *
	 * @param emailAddress	This String holds what is expected to be an email address
	 */
	protected static boolean invalidEmailAddress(String emailAddress) {
		String error = utils.InputValidation.validateEmail(emailAddress);
		if (!error.isEmpty()) {
			ViewAdminHome.alertEmailError.setContentText(error);
			ViewAdminHome.alertEmailError.showAndWait();
			return true;
		}
		return false;
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: performLogout () Method. </p>
	 * 
	 * <p> Description: Protected method that logs this user out of the system and returns to the
	 * login page for future use.</p>
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewAdminHome.theStage);
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: performQuit () Method. </p>
	 * 
	 * <p> Description: Protected method that gracefully terminates the execution of the program.
	 * </p>
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}

package guiFirstAdmin;

import java.sql.SQLException;
import database.Database;
import entityClasses.User;
import javafx.stage.Stage;
import passwordPopUpWindow.Model;
import userNameRecognizerTestbed.UserNameRecognizer;

public class ControllerFirstAdmin {
	/*-********************************************************************************************

	The controller attributes for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	*/
	
	private static String adminUsername = "";
	private static String adminPassword1 = "";
	private static String adminPassword2 = "";		
	protected static Database theDatabase = applicationMain.FoundationsMain.database;		

	/*-********************************************************************************************

	The User Interface Actions for this page
	
	*/
	
	
	/**********
	 * <p> Method: setAdminUsername() </p>
	 * 
	 * <p> Description: This method is called when the user adds text to the username field in the
	 * View.  A private local copy of what was last entered is kept here.</p>
	 * 
	 */
	protected static void setAdminUsername() {
		adminUsername = ViewFirstAdmin.text_AdminUsername.getText();
	}
	
	
	/**********
	 * <p> Method: setAdminPassword1() </p>
	 * 
	 * <p> Description: This method is called when the user adds text to the password 1 field in
	 * the View.  A private local copy of what was last entered is kept here.</p>
	 * 
	 */
	protected static void setAdminPassword1() {
		adminPassword1 = ViewFirstAdmin.text_AdminPassword1.getText();
		ViewFirstAdmin.label_PasswordsDoNotMatch.setText("");
	}
	
	
	/**********
	 * <p> Method: setAdminPassword2() </p>
	 * 
	 * <p> Description: This method is called when the user adds text to the password 2 field in
	 * the View.  A private local copy of what was last entered is kept here.</p>
	 * 
	 */
	protected static void setAdminPassword2() {
		adminPassword2 = ViewFirstAdmin.text_AdminPassword2.getText();		
		ViewFirstAdmin.label_PasswordsDoNotMatch.setText("");
	}
	
	
	/**********
	 * <p> Method: doSetupAdmin() </p>
	 * 
	 * <p> Description: This method is called when the user presses the button to set up the Admin
	 * account.  It start by trying to establish a new user and placing that user into the
	 * database.  If that is successful, we proceed to the UserUpdate page.</p>
	 * 
	 */
	
	
	protected static void doSetupAdmin(Stage ps, int r) {
	    // Check that the username is valid
	    String userNameError = userNameRecognizerTestbed.UserNameRecognizer.checkForValidUserName(adminUsername);
	    if (!userNameError.isEmpty()) {
	        ViewFirstAdmin.label_PasswordsDoNotMatch.setText(""); // Clear any password error
	        ViewFirstAdmin.label_UserNameInvalid.setText("Invalid username: " + userNameError);
	        return;
	    } else {
	        ViewFirstAdmin.label_UserNameInvalid.setText(""); // Clear previous username error
	    }
		// Make sure the two passwords are the same
		if (adminPassword1.compareTo(adminPassword2) == 0) {
	        // Evaluate the password using your FSM
	        String passwordError = passwordPopUpWindow.Model.evaluatePassword(adminPassword1);
	        if (!passwordError.isEmpty()) {
	            // Show the error to the user and clear the password fields
	            ViewFirstAdmin.text_AdminPassword1.setText("");
	            ViewFirstAdmin.text_AdminPassword2.setText("");
	            ViewFirstAdmin.label_PasswordsDoNotMatch.setText(
	                "Password does not meet requirements: " + passwordError
	            );
	            return; // Don't continue to register the user
	        }
			// Create the passwords and proceed to the user home page
        	User user = new User(adminUsername, adminPassword1, "", "", "", "", "", true, false, 
        			false);
            try {
            	// Create a new User object with admin role and register in the database
            	theDatabase.register(user);
            	}
            catch (SQLException e) {
                System.err.println("*** ERROR *** Database error trying to register a user: " + 
                		e.getMessage());
                e.printStackTrace();
                System.exit(0);
            }
            
            // User was established in the database, so force re-login
        	// Clear the password fields and show message
        	ViewFirstAdmin.text_AdminPassword1.setText("");
        	ViewFirstAdmin.text_AdminPassword2.setText("");
        	ViewFirstAdmin.label_PasswordsDoNotMatch.setText("Admin account created successfully. Please log in again.");
        	
        	// Navigate to login page after a short delay
        	javafx.application.Platform.runLater(() -> {
        		try {
        			Thread.sleep(2000); // 2 second delay
        		} catch (InterruptedException e) {
        			Thread.currentThread().interrupt();
        		}
        		guiUserLogin.ViewUserLogin.displayUserLogin(ViewFirstAdmin.theStage);
        	});
		}
		else {
			// The two passwords are NOT the same, so clear the passwords, explain the passwords
			// must be the same, and clear the message as soon as the first character is typed.
			ViewFirstAdmin.text_AdminPassword1.setText("");
			ViewFirstAdmin.text_AdminPassword2.setText("");
			ViewFirstAdmin.label_PasswordsDoNotMatch.setText(
					"The two passwords must match. Please try again!");
		}
	}
	
	
	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 * 
	 */
	protected static void performQuit() {
		System.out.println("Perform Quit");
		System.exit(0);
	}	
}


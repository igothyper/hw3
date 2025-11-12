package guiPasswordChange;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ViewPasswordChange {

	public static Stage theStage;
	public static Scene theScene;
	public static Pane theRootPane = new Pane();

	public static Label label_Title = new Label("Password Change Required");
	public static Label label_Message = new Label("You logged in with a one-time password. Please set a new password.");
	public static Label label_NewPassword1 = new Label("New Password:");
	public static TextField text_NewPassword1 = new PasswordField();
	public static Label label_NewPassword2 = new Label("Confirm Password:");
	public static TextField text_NewPassword2 = new PasswordField();
	public static Label label_ErrorMessage = new Label("");
	public static Button button_ChangePassword = new Button("Change Password");

	public static String username;

	public static void displayPasswordChange(Stage stage, String user) {
		theStage = stage;
		username = user;

		theRootPane.getChildren().clear();

		// Setup title
		label_Title.setFont(Font.font("Arial", 24));
		label_Title.setLayoutX(200);
		label_Title.setLayoutY(50);

		// Setup message
		label_Message.setFont(Font.font("Arial", 14));
		label_Message.setLayoutX(150);
		label_Message.setLayoutY(100);

		// Setup new password 1 label and field
		label_NewPassword1.setFont(Font.font("Arial", 14));
		label_NewPassword1.setLayoutX(150);
		label_NewPassword1.setLayoutY(150);

		text_NewPassword1.setLayoutX(300);
		text_NewPassword1.setLayoutY(148);
		text_NewPassword1.setPrefWidth(250);
		text_NewPassword1.setOnKeyTyped(e -> ControllerPasswordChange.clearError());

		// Setup new password 2 label and field
		label_NewPassword2.setFont(Font.font("Arial", 14));
		label_NewPassword2.setLayoutX(150);
		label_NewPassword2.setLayoutY(200);

		text_NewPassword2.setLayoutX(300);
		text_NewPassword2.setLayoutY(198);
		text_NewPassword2.setPrefWidth(250);
		text_NewPassword2.setOnKeyTyped(e -> ControllerPasswordChange.clearError());

		// Setup error message
		label_ErrorMessage.setFont(Font.font("Arial", 12));
		label_ErrorMessage.setTextFill(Color.RED);
		label_ErrorMessage.setLayoutX(150);
		label_ErrorMessage.setLayoutY(250);
		label_ErrorMessage.setPrefWidth(500);
		label_ErrorMessage.setWrapText(true);

		// Setup button
		button_ChangePassword.setFont(Font.font("Arial", 14));
		button_ChangePassword.setLayoutX(300);
		button_ChangePassword.setLayoutY(300);
		button_ChangePassword.setOnAction(e -> ControllerPasswordChange.doChangePassword(theStage));

		theRootPane.getChildren().addAll(
			label_Title, label_Message,
			label_NewPassword1, text_NewPassword1,
			label_NewPassword2, text_NewPassword2,
			label_ErrorMessage,
			button_ChangePassword
		);

		theScene = new Scene(theRootPane, applicationMain.FoundationsMain.WINDOW_WIDTH,
				applicationMain.FoundationsMain.WINDOW_HEIGHT);
		theStage.setTitle("Change Password");
		theStage.setScene(theScene);
		theStage.show();
	}
}

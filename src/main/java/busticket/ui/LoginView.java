package busticket.ui;

import busticket.model.Administrator;
import busticket.model.Driver;
import busticket.model.User;
import busticket.util.PasswordUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// Staff login screen for ADMIN and DRIVER accounts.
public class LoginView extends VBox {
    private App app;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    public LoginView(App app) {
        this.app = app;
        this.usernameField = new TextField();
        this.passwordField = new PasswordField();
        this.errorLabel = new Label();
        buildUI();
    }

    private void buildUI() {
        setAlignment(Pos.CENTER);
        setSpacing(18);
        setPadding(new Insets(30));

        Label titleLabel = new Label("Staff Login");
        titleLabel.getStyleClass().add("title-label");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(260);
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(260);
        passwordField.setOnAction(e -> handleLogin());

        form.add(new Label("Username:"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(passwordField, 1, 1);

        Button loginButton = new Button("Login");
        loginButton.setOnAction(e -> handleLogin());

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showWelcome());

        HBox buttons = new HBox(12, backButton, loginButton);
        buttons.setAlignment(Pos.CENTER);

        errorLabel.getStyleClass().add("error-label");

        VBox card = new VBox(16, titleLabel, form, buttons, errorLabel);
        card.getStyleClass().add("card");
        card.setMaxWidth(450);
        card.setAlignment(Pos.CENTER);

        getChildren().add(card);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        User user = app.getUsers().get(username);

        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            errorLabel.setText("Wrong username or password");
            return;
        }

        errorLabel.setText("");
        if (user instanceof Administrator) {
            app.showAdmin((Administrator) user);
        } else if (user instanceof Driver) {
            app.showDriver((Driver) user);
        }
    }

    public App getApp() {
        return app;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }
}

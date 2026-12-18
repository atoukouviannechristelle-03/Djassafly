package com.djassafly.ui.auth;

import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.CheckBox;
import java.util.prefs.Preferences;

public final class LoginController {
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private Button loginButton;
    @FXML private Button togglePasswordButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label errorLabel;
    @FXML private CheckBox rememberCheck;
    @FXML private HBox demoBox;
    @FXML private Button demoClientButton;
    @FXML private Button demoAdminButton;
    @FXML private Button demoTransitaireButton;

    private final SceneManager sceneManager;
    private final Preferences preferences =
            Preferences.userNodeForPackage(LoginController.class);

    public LoginController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void initialize() {
        loginButton.setOnAction(event -> login());
        togglePasswordButton.setOnAction(event -> togglePassword());
        registerLink.setOnAction(event -> sceneManager.show(Route.REGISTER));
        phoneField.setOnAction(event -> login());
        passwordField.setOnAction(event -> login());
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());
        boolean demo = Boolean.parseBoolean(System.getProperty("djassafly.demo", "false"));
        demoBox.setVisible(demo);
        demoBox.setManaged(demo);
        if (demo) {
            demoClientButton.setOnAction(event -> demoLogin(
                    "client@djassafly.com", "Client123!"));
            demoAdminButton.setOnAction(event -> demoLogin(
                    "admin@djassafly.com", "Admin123!"));
            demoTransitaireButton.setOnAction(event -> demoLogin(
                    "transitaire@djassafly.com", "Transit123!"));
        }
        String phone = preferences.get("telephone", "");
        if (!phone.isBlank()) {
            phoneField.setText(phone);
            rememberCheck.setSelected(true);
        }
    }

    private void demoLogin(String email, String password) {
        phoneField.setText(email);
        passwordField.setText(password);
        login();
    }

    private void login() {
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        if (phone.isBlank()) {
            showError("Entre ton e-mail ou ton numéro de téléphone.");
            phoneField.requestFocus();
            return;
        }
        boolean email = phone.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
        if (!email && !phone.replaceAll("\\s+", "").matches("[0-9+]{8,15}")) {
            showError("Numéro de téléphone invalide (ex. 0707070707).");
            phoneField.requestFocus();
            return;
        }
        if (password == null || password.isBlank()) {
            showError("Entre ton mot de passe.");
            passwordField.requestFocus();
            return;
        }
        hideMessage();
        loginButton.setDisable(true);
        loginButton.setText("Connexion...");
        try {
            sceneManager.login(email ? phone : phone.replaceAll("\\s+", ""), password);
            if (rememberCheck.isSelected()) {
                preferences.put("telephone", phone);
            } else {
                preferences.remove("telephone");
            }
        } catch (RuntimeException exception) {
            loginButton.setDisable(false);
            loginButton.setText("Se connecter");
            showError(exception.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.getStyleClass().removeAll("msg-erreur", "msg-succes", "msg-info");
        errorLabel.getStyleClass().add("msg-erreur");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideMessage() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void togglePassword() {
        boolean currentlyVisible = visiblePasswordField.isVisible();
        visiblePasswordField.setVisible(!currentlyVisible);
        visiblePasswordField.setManaged(!currentlyVisible);
        passwordField.setVisible(currentlyVisible);
        passwordField.setManaged(currentlyVisible);
        if (!currentlyVisible) {
            visiblePasswordField.setText(passwordField.getText());
            visiblePasswordField.requestFocus();
        } else {
            passwordField.setText(visiblePasswordField.getText());
            passwordField.requestFocus();
        }
    }
}

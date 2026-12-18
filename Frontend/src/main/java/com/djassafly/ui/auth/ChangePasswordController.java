package com.djassafly.ui.auth;

import com.djassafly.ui.data.Session;
import com.djassafly.ui.nav.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

public final class ChangePasswordController {
    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmationField;
    @FXML private Label errorLabel;
    @FXML private Button changeButton;

    private final SceneManager sceneManager;

    public ChangePasswordController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void initialize() {
        changeButton.setOnAction(event -> change());
    }

    private void change() {
        if (oldPasswordField.getText().isBlank()
                || newPasswordField.getText().isBlank()
                || confirmationField.getText().isBlank()) {
            errorLabel.setText("Tous les champs sont obligatoires.");
            return;
        }
        if (!newPasswordField.getText().equals(confirmationField.getText())) {
            errorLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }
        sceneManager.show(sceneManager.defaultRoute(Session.get().getRole()));
    }
}

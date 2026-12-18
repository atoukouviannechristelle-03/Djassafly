package com.djassafly.ui.auth;

import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.data.Facades;
import javafx.fxml.FXML;
import javafx.concurrent.Task;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public final class RegisterController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private TextField addressField;
    @FXML private TextField cityField;
    @FXML private TextField countryField;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;

    private final SceneManager sceneManager;

    public RegisterController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void initialize() {
        registerButton.setOnAction(event -> register());
        loginLink.setOnAction(event -> sceneManager.show(Route.LOGIN));
    }

    private void register() {
        if (lastNameField.getText().isBlank() || firstNameField.getText().isBlank()) {
            showMessage("Renseigne ton nom et ton prénom.", "msg-erreur");
            return;
        }
        if (!emailField.getText().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showMessage("Adresse email invalide (ex. awa@mail.ci).", "msg-erreur");
            return;
        }
        String phone = phoneField.getText().replaceAll("\\s+", "");
        if (!phone.matches("[0-9]{8,15}")) {
            showMessage("Numéro de téléphone invalide (ex. 0707070707).", "msg-erreur");
            return;
        }
        if (passwordField.getText().isBlank()) {
            showMessage("Entre ton mot de passe.", "msg-erreur");
            return;
        }
        if (passwordField.getText().length() < 8) {
            showMessage("Le mot de passe doit contenir au moins 8 caractères.", "msg-erreur");
            return;
        }
        if (addressField.getText().isBlank() || cityField.getText().isBlank()) {
            showMessage("Renseigne l’adresse et la ville.", "msg-erreur");
            return;
        }
        registerButton.setDisable(true);
        registerButton.setText("Création...");
        Task<com.djassafly.ui.data.AuthFacade.AuthResult> task = new Task<>() {
            @Override
            protected com.djassafly.ui.data.AuthFacade.AuthResult call() {
                return Facades.auth().register(
                        lastNameField.getText().trim(),
                        firstNameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().replaceAll("\\s+", "").trim(),
                        passwordField.getText(),
                        addressField.getText().trim(),
                        cityField.getText().trim(),
                        countryField.getText().trim());
            }
        };
        task.setOnSucceeded(event -> {
            registerButton.setDisable(false);
            registerButton.setText("Créer mon compte");
            var result = task.getValue();
            if (result.success()) {
                showMessage("Compte créé. Vous pouvez maintenant vous connecter.", "msg-succes");
                sceneManager.show(Route.LOGIN);
            } else {
                showMessage(result.message(), "msg-erreur");
            }
        });
        task.setOnFailed(event -> {
            registerButton.setDisable(false);
            registerButton.setText("Créer mon compte");
            Throwable failure = task.getException();
            System.err.println("Erreur inscription : " + (failure == null ? "inconnue" : failure));
            showMessage(failure == null ? "Erreur lors de la création du compte."
                    : failure.getMessage(), "msg-erreur");
        });
        new Thread(task, "inscription-djassafly").start();
    }

    private void showMessage(String text, String style) {
        errorLabel.getStyleClass().removeAll("msg-erreur", "msg-succes", "msg-info");
        errorLabel.getStyleClass().add(style);
        errorLabel.setText(text);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}

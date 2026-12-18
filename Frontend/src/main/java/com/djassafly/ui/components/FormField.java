package com.djassafly.ui.components;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public final class FormField extends VBox {
    private final TextField field = new TextField();
    private final Label error = new Label();

    public FormField(String label, String prompt) {
        super(6);
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        field.setPromptText(prompt);
        error.getStyleClass().add("form-field-error");
        error.setWrapText(true);
        getChildren().addAll(labelNode, field, error);
    }

    public TextField getField() {
        return field;
    }

    public void setError(String message) {
        error.setText(message);
    }
}

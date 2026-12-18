package com.djassafly.ui.components;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class EmptyState extends VBox {
    public EmptyState(String message) {
        getStyleClass().add("empty-state");
        Label icon = new Label("○");
        icon.setStyle("-fx-font-size: 42px;");
        Label text = new Label(message);
        text.setWrapText(true);
        getChildren().addAll(icon, text);
    }
}

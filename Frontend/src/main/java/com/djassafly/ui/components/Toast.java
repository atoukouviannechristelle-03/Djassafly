package com.djassafly.ui.components;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public final class Toast {
    private Toast() {
    }

    public static void show(StackPane root, String message, boolean success) {
        Label toast = new Label(message);
        toast.getStyleClass().addAll("toast", success ? "success" : "error");
        StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
        root.getChildren().add(toast);
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(event -> Platform.runLater(() -> root.getChildren().remove(toast)));
        pause.play();
    }
}

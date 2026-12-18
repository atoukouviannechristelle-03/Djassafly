package com.djassafly.ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class OrderStepper extends HBox {
    private static final String[] STEPS = {
            "PANIER", "PAYEE", "ACHETEE", "RECUE ENTREPOT", "EXPEDIEE", "ARRIVEE"
    };

    public OrderStepper(String status) {
        setAlignment(Pos.TOP_CENTER);
        setSpacing(0);
        getStyleClass().add("order-stepper");
        int current = index(status);
        for (int i = 0; i < STEPS.length; i++) {
            VBox step = new VBox(7);
            step.setAlignment(Pos.TOP_CENTER);
            HBox.setHgrow(step, Priority.ALWAYS);

            StackPane circle = new StackPane();
            circle.getStyleClass().addAll("step-circle",
                    i < current ? "step-done" : i == current ? "step-current" : "step-future");
            circle.getChildren().add(new Label(i < current ? "✓" : Integer.toString(i + 1)));

            Label label = new Label(STEPS[i]);
            label.getStyleClass().addAll("step-label",
                    i <= current ? "step-label-active" : "step-label-future");
            step.getChildren().addAll(circle, label);
            getChildren().add(step);
        }
    }

    private static int index(String status) {
        if (status == null) return 0;
        for (int i = 0; i < STEPS.length; i++) {
            if (STEPS[i].replace(" ", "_").equals(status)) return i;
        }
        return status.equals("PANIER") ? 0 : 0;
    }
}

package com.djassafly.ui.nav;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class ScreenController {
    @FXML protected StackPane root;

    @FXML
    protected void initialize() {
        root.getChildren().add(ScreenFactory.create(route()));
    }

    protected Route route() {
        return Route.valueOf(root.getUserData().toString());
    }
}

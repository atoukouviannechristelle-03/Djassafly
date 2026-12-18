package com.djassafly.ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;

public final class ActionButtonsCell<S> extends TableCell<S, String> {
    private final HBox buttons = new HBox(6);

    public ActionButtonsCell(String... labels) {
        buttons.setAlignment(Pos.CENTER_LEFT);
        for (String label : labels) {
            Button button = new Button(label);
            button.getStyleClass().addAll("secondary-button", "action-button");
            button.setMinHeight(28);
            buttons.getChildren().add(button);
        }
    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setGraphic(empty ? null : buttons);
        setText(null);
    }
}

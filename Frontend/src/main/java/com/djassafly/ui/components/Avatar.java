package com.djassafly.ui.components;

import javafx.scene.control.Label;

public final class Avatar extends Label {
    public Avatar(String initials, double size) {
        super(initials.substring(0, Math.min(2, initials.length())).toUpperCase());
        getStyleClass().add("avatar");
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
    }
}

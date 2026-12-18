package com.djassafly.ui.components;

import javafx.scene.control.Label;

public final class IconFactory {
    private IconFactory() {
    }

    public static Label text(String glyph) {
        Label icon = new Label(glyph);
        icon.getStyleClass().add("icon");
        return icon;
    }
}

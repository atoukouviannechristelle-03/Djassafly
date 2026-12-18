package com.djassafly.ui.theme;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;

public final class DebugLayout {
    private DebugLayout() {
    }

    public static void install(Scene scene) {
        if (!Boolean.getBoolean("djassafly.debug")) {
            return;
        }
        scene.rootProperty().addListener((observable, oldRoot, newRoot) -> apply(newRoot));
        apply(scene.getRoot());
    }

    private static void apply(Parent root) {
        if (root == null) {
            return;
        }
        root.lookupAll("*").forEach(node -> {
            if (node instanceof Region region) {
                region.setStyle(region.getStyle()
                        + ";-fx-border-color:#ff00ff;-fx-border-width:1;");
                region.widthProperty().addListener((observable, oldValue, newValue) -> {
                    if (region.getParent() instanceof Region parent
                            && newValue.doubleValue() > parent.getWidth()) {
                        System.out.println("Layout overflow: " + region
                                + " width=" + newValue
                                + " parent=" + parent.getWidth());
                    }
                });
            }
        });
    }
}
